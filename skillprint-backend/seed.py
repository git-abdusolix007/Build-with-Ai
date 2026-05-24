from __future__ import annotations

import asyncio
import csv
import json
from pathlib import Path
from typing import Any

from database import Base, SessionLocal, engine
from models import Exam, ExamScore, LearningNarrative, Professor, Question, SkillProfile, Student
from services import skill_service

ROOT_DIR = Path(__file__).resolve().parent
CSV_DIR = ROOT_DIR / 'demo_csvs'
JOBS_FILE = ROOT_DIR / 'demo_jobs.json'


BLOOM_MAX_SCORE = {
    'Recall': 8.0,
    'Understand': 9.0,
    'Apply': 10.0,
    'Analyse': 12.0,
    'Evaluate': 13.0,
    'Create': 14.0,
}


STUDENTS: list[dict[str, Any]] = [
    {'name': 'Aziz Tashmatov', 'email': 'aziz@uni.uz', 'year': 3, 'gpa': 3.9, 'persona': 'algorithm-heavy'},
    {'name': 'Bobur Karimov', 'email': 'bobur@uni.uz', 'year': 3, 'gpa': 3.8, 'persona': 'theory-heavy'},
    {'name': 'Dilnoza Mirzaeva', 'email': 'dilnoza@uni.uz', 'year': 2, 'gpa': 4.0, 'persona': 'strong-analytical'},
    {'name': 'Malika Rashidova', 'email': 'malika@uni.uz', 'year': 3, 'gpa': 3.9, 'persona': 'systems-engineering'},
    {'name': 'Jasur Ergashev', 'email': 'jasur@uni.uz', 'year': 4, 'gpa': 3.7, 'persona': 'weak-practical'},
    {'name': 'Kamola Yuldasheva', 'email': 'kamola@uni.uz', 'year': 2, 'gpa': 3.8, 'persona': 'applied-ml'},
    {'name': 'Timur Akhmedov', 'email': 'timur@uni.uz', 'year': 4, 'gpa': 3.85, 'persona': 'backend-systems'},
    {'name': 'Saida Kadirova', 'email': 'saida@uni.uz', 'year': 3, 'gpa': 3.92, 'persona': 'applied-ml'},
    {'name': 'Oybek Rakhimov', 'email': 'oybek@uni.uz', 'year': 3, 'gpa': 3.75, 'persona': 'data-analyst'},
    {'name': 'Madina Tursunova', 'email': 'madina@uni.uz', 'year': 4, 'gpa': 3.88, 'persona': 'balanced'},
    {'name': 'Sherzod Ibragimov', 'email': 'sherzod@uni.uz', 'year': 2, 'gpa': 3.95, 'persona': 'algorithm-heavy'},
    {'name': 'Zarina Usmanova', 'email': 'zarina@uni.uz', 'year': 4, 'gpa': 3.91, 'persona': 'theory-heavy'},
    {'name': 'Bekzod Kholmatov', 'email': 'bekzod@uni.uz', 'year': 2, 'gpa': 3.62, 'persona': 'weak-practical'},
    {'name': 'Nigina Abduvaliyeva', 'email': 'nigina@uni.uz', 'year': 3, 'gpa': 3.97, 'persona': 'strong-analytical'},
    {'name': 'Farrukh Sobirov', 'email': 'farrukh@uni.uz', 'year': 4, 'gpa': 3.84, 'persona': 'systems-engineering'},
    {'name': 'Mohira Karimova', 'email': 'mohira@uni.uz', 'year': 3, 'gpa': 3.93, 'persona': 'applied-ml'},
    {'name': 'Akmal Yuldoshev', 'email': 'akmal@uni.uz', 'year': 2, 'gpa': 3.79, 'persona': 'balanced'},
    {'name': 'Shaxzoda Ergasheva', 'email': 'shaxzoda@uni.uz', 'year': 3, 'gpa': 3.86, 'persona': 'data-analyst'},
]


PERSONA_SKILLS: dict[str, dict[str, float]] = {
    'algorithm-heavy': {'algorithms': 0.93, 'ml': 0.68, 'systems': 0.58, 'theory': 0.86, 'data': 0.66},
    'applied-ml': {'algorithms': 0.70, 'ml': 0.94, 'systems': 0.66, 'theory': 0.72, 'data': 0.88},
    'systems-engineering': {'algorithms': 0.72, 'ml': 0.62, 'systems': 0.95, 'theory': 0.68, 'data': 0.74},
    'theory-heavy': {'algorithms': 0.84, 'ml': 0.60, 'systems': 0.52, 'theory': 0.95, 'data': 0.63},
    'balanced': {'algorithms': 0.79, 'ml': 0.77, 'systems': 0.80, 'theory': 0.78, 'data': 0.76},
    'weak-practical': {'algorithms': 0.55, 'ml': 0.58, 'systems': 0.48, 'theory': 0.69, 'data': 0.57},
    'strong-analytical': {'algorithms': 0.88, 'ml': 0.83, 'systems': 0.73, 'theory': 0.90, 'data': 0.85},
    'backend-systems': {'algorithms': 0.78, 'ml': 0.57, 'systems': 0.96, 'theory': 0.74, 'data': 0.72},
    'data-analyst': {'algorithms': 0.67, 'ml': 0.82, 'systems': 0.64, 'theory': 0.71, 'data': 0.93},
}


EXAM_BLUEPRINTS: list[dict[str, Any]] = [
    {
        'title': 'Linear Algebra Midterm',
        'subject': 'Linear Algebra',
        'professor_id': 1,
        'slug': 'linear_algebra_scores',
        'questions': [
            {
                'text': 'State the definition of a vector space and list its axioms.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Vector Spaces',
                'subtopic_tag': 'Vector Space Axioms',
                'bloom_level': 'Recall',
                'domains': {'theory': 0.8, 'algorithms': 0.2},
            },
            {
                'text': 'Explain what linear independence means for a set of vectors.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Linear Independence',
                'subtopic_tag': 'Independence Criteria',
                'bloom_level': 'Understand',
                'domains': {'theory': 0.7, 'algorithms': 0.3},
            },
            {
                'text': 'Calculate the determinant of a 3x3 matrix using cofactor expansion.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Determinants',
                'subtopic_tag': 'Cofactor Expansion',
                'bloom_level': 'Apply',
                'domains': {'theory': 0.65, 'algorithms': 0.35},
            },
            {
                'text': 'Find all eigenvalues of matrix B = [[4,1],[2,3]].',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Eigenvalues',
                'subtopic_tag': 'Characteristic Polynomial',
                'bloom_level': 'Apply',
                'domains': {'theory': 0.7, 'algorithms': 0.3},
            },
            {
                'text': 'Interpret the geometric meaning of the eigenvalues found.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Eigenvalues',
                'subtopic_tag': 'Geometric Interpretation',
                'bloom_level': 'Analyse',
                'domains': {'theory': 0.8, 'systems': 0.2},
            },
            {
                'text': 'Prove that an invertible matrix has no zero eigenvalue.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Eigenvalues',
                'subtopic_tag': 'Proof Techniques',
                'bloom_level': 'Evaluate',
                'domains': {'theory': 0.9, 'algorithms': 0.1},
            },
            {
                'text': 'Perform matrix multiplication A*B where A and B are 2x2 matrices.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Matrix Operations',
                'subtopic_tag': 'Matrix Multiplication',
                'bloom_level': 'Apply',
                'domains': {'theory': 0.5, 'algorithms': 0.5},
            },
            {
                'text': 'Determine whether three vectors form a basis for R3.',
                'subject_tag': 'Linear Algebra',
                'topic_tag': 'Basis',
                'subtopic_tag': 'Basis Verification',
                'bloom_level': 'Analyse',
                'domains': {'theory': 0.75, 'algorithms': 0.25},
            },
        ],
    },
    {
        'title': 'Algorithms Quiz',
        'subject': 'Algorithms',
        'professor_id': 2,
        'slug': 'algorithms_quiz_scores',
        'questions': [
            {
                'text': 'Define time complexity and Big O notation.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Complexity Analysis',
                'subtopic_tag': 'Big O Notation',
                'bloom_level': 'Recall',
                'domains': {'algorithms': 0.8, 'theory': 0.2},
            },
            {
                'text': 'Describe how merge sort works step-by-step.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Sorting',
                'subtopic_tag': 'Merge Sort',
                'bloom_level': 'Understand',
                'domains': {'algorithms': 0.75, 'theory': 0.25},
            },
            {
                'text': 'Implement binary search on a sorted integer array.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Search',
                'subtopic_tag': 'Binary Search',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.9, 'systems': 0.1},
            },
            {
                'text': 'Write pseudocode for Dijkstra shortest path algorithm.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Dijkstra',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.85, 'systems': 0.15},
            },
            {
                'text': 'Analyse worst-case time complexity of quicksort and explain when it occurs.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Complexity Analysis',
                'subtopic_tag': 'Quicksort Worst Case',
                'bloom_level': 'Analyse',
                'domains': {'algorithms': 0.8, 'theory': 0.2},
            },
            {
                'text': 'Compare dynamic programming and greedy approaches for 0-1 knapsack.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Dynamic Programming',
                'subtopic_tag': 'Knapsack',
                'bloom_level': 'Evaluate',
                'domains': {'algorithms': 0.7, 'theory': 0.3},
            },
            {
                'text': 'Implement a stack using two queues.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Data Structures',
                'subtopic_tag': 'Stack from Queues',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.8, 'systems': 0.2},
            },
            {
                'text': 'Determine if a directed graph has a cycle using DFS.',
                'subject_tag': 'Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Cycle Detection',
                'bloom_level': 'Analyse',
                'domains': {'algorithms': 0.85, 'theory': 0.15},
            },
        ],
    },
    {
        'title': 'Data Structures & Algorithms Midterm',
        'subject': 'Data Structures & Algorithms',
        'professor_id': 2,
        'slug': 'algorithms_scores',
        'questions': [
            {
                'text': 'Design a dynamic programming solution for longest increasing subsequence.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Dynamic Programming',
                'subtopic_tag': 'LIS Optimization',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.9, 'theory': 0.1},
            },
            {
                'text': 'Compare adjacency list and adjacency matrix for sparse graph workloads.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Graph Representation',
                'bloom_level': 'Analyse',
                'domains': {'algorithms': 0.75, 'systems': 0.25},
            },
            {
                'text': 'Prove amortized O(1) complexity for dynamic array append.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Complexity Analysis',
                'subtopic_tag': 'Amortized Analysis',
                'bloom_level': 'Evaluate',
                'domains': {'algorithms': 0.65, 'theory': 0.35},
            },
            {
                'text': 'Implement topological sort and detect invalid dependencies.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Topological Sort',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.8, 'systems': 0.2},
            },
            {
                'text': 'Explain tradeoffs between AVL and Red-Black trees in production.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Balanced Trees',
                'subtopic_tag': 'AVL vs Red-Black',
                'bloom_level': 'Analyse',
                'domains': {'algorithms': 0.7, 'systems': 0.3},
            },
            {
                'text': 'Derive recurrence and solve runtime of divide-and-conquer algorithm.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Complexity Analysis',
                'subtopic_tag': 'Master Theorem',
                'bloom_level': 'Analyse',
                'domains': {'algorithms': 0.75, 'theory': 0.25},
            },
            {
                'text': 'Build an LRU cache using hash map and doubly linked list.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Data Structures',
                'subtopic_tag': 'LRU Cache',
                'bloom_level': 'Create',
                'domains': {'algorithms': 0.7, 'systems': 0.3},
            },
            {
                'text': 'Apply union-find to count connected components efficiently.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Disjoint Set Union',
                'bloom_level': 'Apply',
                'domains': {'algorithms': 0.85, 'theory': 0.15},
            },
            {
                'text': 'Optimize Dijkstra for large sparse graphs and justify data structure choices.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Graph Algorithms',
                'subtopic_tag': 'Priority Queue Optimization',
                'bloom_level': 'Evaluate',
                'domains': {'algorithms': 0.7, 'systems': 0.3},
            },
            {
                'text': 'Design a complexity-aware test plan for a custom sorting module.',
                'subject_tag': 'Data Structures & Algorithms',
                'topic_tag': 'Sorting',
                'subtopic_tag': 'Testing and Benchmarking',
                'bloom_level': 'Create',
                'domains': {'algorithms': 0.65, 'systems': 0.35},
            },
        ],
    },
    {
        'title': 'Machine Learning Fundamentals',
        'subject': 'Machine Learning',
        'professor_id': 1,
        'slug': 'ml_scores',
        'questions': [
            {
                'text': 'Explain bias-variance tradeoff in supervised learning.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Model Evaluation',
                'subtopic_tag': 'Bias-Variance',
                'bloom_level': 'Understand',
                'domains': {'ml': 0.75, 'theory': 0.25},
            },
            {
                'text': 'Implement linear regression with gradient descent from scratch.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Linear Regression',
                'subtopic_tag': 'Gradient Descent',
                'bloom_level': 'Apply',
                'domains': {'ml': 0.85, 'algorithms': 0.15},
            },
            {
                'text': 'Select appropriate metrics for an imbalanced binary classification problem.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Classification',
                'subtopic_tag': 'Evaluation Metrics',
                'bloom_level': 'Analyse',
                'domains': {'ml': 0.7, 'data': 0.3},
            },
            {
                'text': 'Tune regularization hyperparameters for overfitting control.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Regularization',
                'subtopic_tag': 'L1/L2 Penalties',
                'bloom_level': 'Apply',
                'domains': {'ml': 0.8, 'theory': 0.2},
            },
            {
                'text': 'Compare decision trees and random forests for tabular datasets.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Ensemble Methods',
                'subtopic_tag': 'Random Forest',
                'bloom_level': 'Evaluate',
                'domains': {'ml': 0.75, 'data': 0.25},
            },
            {
                'text': 'Interpret confusion matrix and derive precision/recall/F1.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Classification',
                'subtopic_tag': 'Confusion Matrix',
                'bloom_level': 'Apply',
                'domains': {'ml': 0.65, 'data': 0.35},
            },
            {
                'text': 'Design feature engineering pipeline for house price prediction.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Feature Engineering',
                'subtopic_tag': 'Feature Pipelines',
                'bloom_level': 'Create',
                'domains': {'ml': 0.6, 'data': 0.4},
            },
            {
                'text': 'Explain stochastic gradient descent convergence behavior.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Optimization',
                'subtopic_tag': 'SGD Dynamics',
                'bloom_level': 'Analyse',
                'domains': {'ml': 0.8, 'theory': 0.2},
            },
            {
                'text': 'Propose train/validation/test split strategy for temporal data.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Model Validation',
                'subtopic_tag': 'Time-based Split',
                'bloom_level': 'Evaluate',
                'domains': {'ml': 0.7, 'data': 0.3},
            },
            {
                'text': 'Build logistic regression classifier and justify threshold selection.',
                'subject_tag': 'Machine Learning',
                'topic_tag': 'Classification',
                'subtopic_tag': 'Logistic Regression',
                'bloom_level': 'Apply',
                'domains': {'ml': 0.85, 'data': 0.15},
            },
        ],
    },
    {
        'title': 'Software Engineering & Systems Design',
        'subject': 'Software Engineering',
        'professor_id': 2,
        'slug': 'systems_design_scores',
        'questions': [
            {
                'text': 'Design REST API contract for an exam analytics service.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'API Design',
                'subtopic_tag': 'RESTful Contracts',
                'bloom_level': 'Create',
                'domains': {'systems': 0.75, 'data': 0.25},
            },
            {
                'text': 'Model normalized relational schema for student performance tracking.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Database Modeling',
                'subtopic_tag': 'Normalization',
                'bloom_level': 'Apply',
                'domains': {'systems': 0.6, 'data': 0.4},
            },
            {
                'text': 'Choose between monolith and microservices for a campus LMS.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'System Architecture',
                'subtopic_tag': 'Monolith vs Microservices',
                'bloom_level': 'Evaluate',
                'domains': {'systems': 0.8, 'theory': 0.2},
            },
            {
                'text': 'Design caching strategy for high-traffic profile dashboard endpoint.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Performance Engineering',
                'subtopic_tag': 'Caching Layers',
                'bloom_level': 'Analyse',
                'domains': {'systems': 0.85, 'algorithms': 0.15},
            },
            {
                'text': 'Define CI/CD pipeline stages for quality and reliability.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'DevOps',
                'subtopic_tag': 'CI/CD',
                'bloom_level': 'Understand',
                'domains': {'systems': 0.7, 'theory': 0.3},
            },
            {
                'text': 'Assess tradeoffs in eventual consistency for distributed systems.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Distributed Systems',
                'subtopic_tag': 'Consistency Models',
                'bloom_level': 'Evaluate',
                'domains': {'systems': 0.75, 'theory': 0.25},
            },
            {
                'text': 'Design role-based access control for professor/student portals.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Security Engineering',
                'subtopic_tag': 'RBAC',
                'bloom_level': 'Apply',
                'domains': {'systems': 0.8, 'data': 0.2},
            },
            {
                'text': 'Create sequence diagram for asynchronous score ingestion workflow.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'System Architecture',
                'subtopic_tag': 'Asynchronous Processing',
                'bloom_level': 'Create',
                'domains': {'systems': 0.7, 'algorithms': 0.3},
            },
            {
                'text': 'Diagnose bottlenecks using logging and observability signals.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Observability',
                'subtopic_tag': 'Tracing and Metrics',
                'bloom_level': 'Analyse',
                'domains': {'systems': 0.7, 'data': 0.3},
            },
            {
                'text': 'Propose rollback and incident response strategy for failed deployment.',
                'subject_tag': 'Software Engineering',
                'topic_tag': 'Reliability Engineering',
                'subtopic_tag': 'Incident Response',
                'bloom_level': 'Evaluate',
                'domains': {'systems': 0.8, 'theory': 0.2},
            },
        ],
    },
]


DEMO_JOBS = [
    {
        'title': 'Backend Python Engineer',
        'description': 'We are hiring a Backend Python Engineer to build scalable APIs for an academic analytics platform.',
        'responsibilities': [
            'Design and maintain FastAPI services and REST endpoints.',
            'Implement database models, migrations, and query optimization strategies.',
            'Collaborate with frontend engineers on API contracts and performance.',
        ],
        'requirements': [
            'Strong Python backend development experience.',
            'Hands-on API Design and System Architecture exposure.',
            'Practical understanding of Database Modeling and performance tuning.',
        ],
        'desired_competencies': ['API Design', 'Database Modeling', 'System Architecture', 'Performance Engineering'],
    },
    {
        'title': 'ML Engineering Intern',
        'description': 'Join our ML team to prototype learning analytics models and deploy experimentation pipelines.',
        'responsibilities': [
            'Build baseline models for student outcome prediction.',
            'Implement feature pipelines and evaluate model performance.',
            'Document experimental findings for technical and non-technical teams.',
        ],
        'requirements': [
            'Foundation in Machine Learning and Optimization.',
            'Understanding of Linear Regression, Classification, and validation metrics.',
            'Ability to reason about Gradient Descent and regularization.',
        ],
        'desired_competencies': ['Machine Learning', 'Linear Regression', 'Classification', 'Gradient Descent'],
    },
    {
        'title': 'Data Analyst',
        'description': 'Seeking a Data Analyst to transform educational assessment data into actionable insights.',
        'responsibilities': [
            'Analyze score trends and student performance distributions.',
            'Build dashboards and recurring data reports for faculty.',
            'Work with stakeholders to define decision-driving metrics.',
        ],
        'requirements': [
            'Strong data interpretation and statistics foundations.',
            'Ability to design metric frameworks and explain results clearly.',
            'Familiarity with SQL-style thinking and data quality controls.',
        ],
        'desired_competencies': ['Data Analysis', 'Model Evaluation', 'Statistics', 'Reporting'],
    },
    {
        'title': 'Full Stack Developer',
        'description': 'Build end-to-end features across analytics dashboards, APIs, and data ingestion workflows.',
        'responsibilities': [
            'Develop frontend features and backend APIs collaboratively.',
            'Own feature delivery from database design to UI integration.',
            'Improve reliability, testing, and deployment quality.',
        ],
        'requirements': [
            'Balanced engineering profile across algorithms and systems.',
            'Comfort with API Design, Data Structures, and DevOps fundamentals.',
            'Strong debugging and cross-functional communication skills.',
        ],
        'desired_competencies': ['API Design', 'Data Structures', 'System Architecture', 'DevOps'],
    },
    {
        'title': 'Algorithmic Problem Solving Tutor',
        'description': 'Teach advanced algorithmic thinking to university students preparing for contests and interviews.',
        'responsibilities': [
            'Mentor students on Dynamic Programming and Graph Algorithms.',
            'Create structured practice plans around Complexity Analysis.',
            'Review student solutions and provide rigorous feedback.',
        ],
        'requirements': [
            'Exceptional Algorithms and Theory performance.',
            'Ability to explain proofs and optimization strategies clearly.',
            'Experience with competitive programming style problem solving.',
        ],
        'desired_competencies': ['Dynamic Programming', 'Graph Algorithms', 'Complexity Analysis', 'Proof Techniques'],
    },
]


def _build_student_models() -> tuple[list[Student], dict[str, str]]:
    student_models: list[Student] = []
    persona_by_email: dict[str, str] = {}
    for row in STUDENTS:
        student_models.append(
            Student(
                name=row['name'],
                email=row['email'],
                year=row['year'],
                gpa=row['gpa'],
            )
        )
        persona_by_email[row['email']] = row['persona']
    return student_models, persona_by_email


def _create_question(exam_id: int, question_data: dict[str, Any]) -> Question:
    bloom_level = question_data['bloom_level']
    max_score = BLOOM_MAX_SCORE.get(bloom_level, 10.0)
    return Question(
        exam_id=exam_id,
        text=question_data['text'],
        subject_tag=question_data['subject_tag'],
        topic_tag=question_data['topic_tag'],
        subtopic_tag=question_data['subtopic_tag'],
        bloom_level=bloom_level,
        max_score=max_score,
    )


def _compute_score_ratio(student_skill: dict[str, float], question_domains: dict[str, float], bloom_level: str, student_id: int, question_id: int) -> float:
    weighted_skill = 0.0
    total_weight = 0.0
    for domain, weight in question_domains.items():
        weighted_skill += student_skill.get(domain, 0.55) * weight
        total_weight += weight

    base = (weighted_skill / total_weight) if total_weight else 0.55
    bloom_penalty = {
        'Recall': 0.02,
        'Understand': 0.04,
        'Apply': 0.07,
        'Analyse': 0.11,
        'Evaluate': 0.13,
        'Create': 0.15,
    }.get(bloom_level, 0.08)

    jitter = (((student_id * 31 + question_id * 17) % 9) - 4) * 0.012
    ratio = 0.26 + (0.82 * base) - bloom_penalty + jitter
    return max(0.15, min(0.99, ratio))


def _narrative_for_student(student: Student, profiles: list[SkillProfile]) -> str:
    if not profiles:
        return f'{student.name} has not accumulated enough assessment evidence yet. Additional exam data is required.'

    ordered = sorted(profiles, key=lambda p: p.avg_score, reverse=True)
    strongest = ordered[:3]
    weakest = ordered[-2:]

    strong_bits = ', '.join(f'{p.topic} ({round(p.avg_score * 100)}%)' for p in strongest)
    weak_bits = ', '.join(f'{p.topic} ({round(p.avg_score * 100)}%)' for p in weakest)

    return (
        f'{student.name} shows strongest performance in {strong_bits}. '
        f'Growth opportunities are most visible in {weak_bits}. '
        'A focused study plan combining retrieval practice and applied project tasks is recommended to improve transfer performance.'
    )


def _export_exam_csv(slug: str, score_rows: list[ExamScore]) -> None:
    CSV_DIR.mkdir(parents=True, exist_ok=True)
    path = CSV_DIR / f'{slug}.csv'
    with path.open('w', newline='', encoding='utf-8') as fh:
        writer = csv.writer(fh)
        writer.writerow(['student_id', 'question_id', 'score'])
        for row in score_rows:
            writer.writerow([row.student_id, row.question_id, row.score])


async def main() -> None:
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)

    db = SessionLocal()
    try:
        professors = [
            Professor(name='Dr. Alisher Nazarov', email='alisher@university.uz', department='Mathematics'),
            Professor(name='Dr. Nodira Yusupova', email='nodira@university.uz', department='Computer Science'),
        ]
        db.add_all(professors)
        db.commit()

        student_models, persona_by_email = _build_student_models()
        db.add_all(student_models)
        db.commit()
        for student in student_models:
            db.refresh(student)

        exams: list[Exam] = []
        question_specs_by_exam: dict[int, list[dict[str, Any]]] = {}
        slug_by_exam_id: dict[int, str] = {}
        for exam_blueprint in EXAM_BLUEPRINTS:
            exam = Exam(
                title=exam_blueprint['title'],
                subject=exam_blueprint['subject'],
                professor_id=exam_blueprint['professor_id'],
            )
            db.add(exam)
            db.commit()
            db.refresh(exam)
            exams.append(exam)
            question_specs_by_exam[exam.id] = exam_blueprint['questions']
            slug_by_exam_id[exam.id] = exam_blueprint['slug']

            question_rows = [_create_question(exam.id, q) for q in exam_blueprint['questions']]
            db.add_all(question_rows)
            db.commit()

        all_scores: list[ExamScore] = []
        csv_export_map: dict[str, list[ExamScore]] = {
            'linear_algebra_scores': [],
            'algorithms_quiz_scores': [],
            'algorithms_scores': [],
            'ml_scores': [],
            'systems_design_scores': [],
        }

        for exam in exams:
            specs = question_specs_by_exam[exam.id]
            question_rows = db.query(Question).filter(Question.exam_id == exam.id).order_by(Question.id.asc()).all()
            for student in student_models:
                skill_vector = PERSONA_SKILLS[persona_by_email[student.email]]
                for idx, question in enumerate(question_rows):
                    question_spec = specs[idx]
                    ratio = _compute_score_ratio(
                        skill_vector,
                        question_spec['domains'],
                        question_spec['bloom_level'],
                        student.id,
                        question.id,
                    )
                    score_value = round(question.max_score * ratio, 2)
                    score_row = ExamScore(
                        exam_id=exam.id,
                        student_id=student.id,
                        question_id=question.id,
                        score=score_value,
                    )
                    all_scores.append(score_row)

                    slug_key = slug_by_exam_id.get(exam.id)
                    if slug_key in csv_export_map:
                        csv_export_map[slug_key].append(score_row)

        db.add_all(all_scores)
        db.commit()

        narrative_rows: list[LearningNarrative] = []
        for student in student_models:
            profiles = skill_service.recalculate_profile(student.id, db)
            narrative_rows.append(LearningNarrative(student_id=student.id, text=_narrative_for_student(student, profiles)))

        db.add_all(narrative_rows)
        db.commit()

        for slug, rows in csv_export_map.items():
            _export_exam_csv(slug, rows)

        with JOBS_FILE.open('w', encoding='utf-8') as fh:
            json.dump(DEMO_JOBS, fh, indent=2, ensure_ascii=False)

        print('Enhanced demo seed complete.')
        print(f'Professors: {len(professors)} | Students: {len(student_models)} | Exams: {len(exams)} | Scores: {len(all_scores)}')
        print(f'Skill profiles: {db.query(SkillProfile).count()} | Narratives: {db.query(LearningNarrative).count()}')
        print(f'CSV files written to: {CSV_DIR}')
        print(f'Job descriptions file: {JOBS_FILE}')
    finally:
        db.close()


if __name__ == '__main__':
    asyncio.run(main())
