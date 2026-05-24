import { Exam, JobMatchResult, Question, Student, TagResponse } from './types';

export const demoExam: Exam = {
  id: 1,
  title: 'Linear Algebra Midterm',
  questionCount: 8,
};

export const demoQuestions: Question[] = [
  {
    id: 1,
    order: 1,
    text: 'Determine the eigenvalues and corresponding eigenvectors for the given 3x3 matrix...',
    subject: 'Linear Algebra',
    topic: 'Eigenvalues',
    bloomLevel: 'Apply',
  },
  {
    id: 2,
    order: 2,
    text: 'Prove that if a matrix A is orthogonal, its determinant is either 1 or -1.',
    subject: 'Linear Algebra',
    topic: 'Determinants',
    bloomLevel: 'Evaluate',
  },
  {
    id: 3,
    order: 3,
    text: 'Find the basis for the null space of the following matrix transformation T(x) = Ax.',
    subject: 'Linear Algebra',
    topic: 'Vector Spaces',
    bloomLevel: 'Analyze',
  },
];

export const demoTagResponse: TagResponse = {
  tags: [
    { label: 'Linear Algebra', category: 'subject' },
    { label: 'Eigenvalues', category: 'topic' },
    { label: 'Apply', category: 'bloom' },
  ],
};

export const demoStudents: Student[] = [
  {
    id: 'aziz-tashmatov',
    name: 'Aziz Tashmatov',
    year: '3rd Year',
    major: 'Computer Science',
    gpa: 3.9,
    semester: 'Spring 2025',
    overallScore: 68,
    strongest: 'Algorithms',
    focusArea: 'Geometry',
    skills: [
      { axis: 'Algorithms', score: 92, subject: 'Computer Science', topic: 'Algorithms' },
      { axis: 'Data Structures', score: 88, subject: 'Computer Science', topic: 'Data Structures' },
      { axis: 'Calculus', score: 75, subject: 'Mathematics', topic: 'Calculus' },
      { axis: 'Linear Algebra', score: 61, subject: 'Mathematics', topic: 'Linear Algebra' },
      { axis: 'Statistics', score: 55, subject: 'Mathematics', topic: 'Statistics' },
      { axis: 'Geometry', score: 38, subject: 'Mathematics', topic: 'Geometry' },
    ],
    narrative: {
      text: 'Aziz demonstrates exceptional aptitude in computational logic and algorithmic thinking, consistently scoring in the top percentile. However, foundational spatial mathematics and geometric reasoning present ongoing challenges that require targeted remediation. A focus on visual-spatial exercises is recommended to bridge this gap.',
      generatedAt: '2025-01-15',
    },
    topicBreakdown: [
      {
        subject: 'Algorithms',
        score: 92,
        topics: [
          { name: 'Graph Algorithms', score: 95 },
          { name: 'Dynamic Programming', score: 90 },
        ],
      },
      {
        subject: 'Geometry',
        score: 38,
        topics: [
          { name: 'Euclidean Space', score: 45 },
          { name: 'Trigonometry', score: 30 },
          { name: 'Analytic Geometry', score: 39 },
        ],
      },
      {
        subject: 'Calculus',
        score: 75,
        topics: [
          { name: 'Differentiation', score: 79 },
          { name: 'Integration', score: 71 },
        ],
      },
    ],
    strengths: [
      { name: 'Algorithms - Apply level', score: 92 },
      { name: 'Data Structures', score: 88 },
      { name: 'Calculus', score: 75 },
      { name: 'Software Engineering', score: 68 },
      { name: 'Database Systems', score: 65 },
    ],
    growthAreas: [
      { name: 'Geometry', score: 38 },
      { name: 'Statistics', score: 45 },
      { name: 'Linear Algebra', score: 52 },
    ],
  },
  {
    id: 'malika-rashidova',
    name: 'Malika Rashidova',
    year: '4th Year',
    major: 'Computer Science',
    gpa: 3.7,
    semester: 'Spring 2025',
    overallScore: 82,
    strongest: 'Data Structures',
    focusArea: 'Statistics',
    skills: [
      { axis: 'Algorithms', score: 84 },
      { axis: 'Data Structures', score: 90 },
      { axis: 'Calculus', score: 77 },
      { axis: 'Linear Algebra', score: 80 },
      { axis: 'Statistics', score: 62 },
      { axis: 'Geometry', score: 74 },
    ],
    narrative: {
      text: 'Malika has a stable and advanced profile, with notable strengths in core computer science foundations and consistent analytical performance across assessments.',
    },
    topicBreakdown: [
      {
        subject: 'Data Structures',
        score: 90,
        topics: [
          { name: 'Trees', score: 93 },
          { name: 'Hash Maps', score: 89 },
        ],
      },
      {
        subject: 'Statistics',
        score: 62,
        topics: [
          { name: 'Probability', score: 60 },
          { name: 'Distributions', score: 64 },
        ],
      },
    ],
    strengths: [
      { name: 'Data Structures', score: 90 },
      { name: 'Algorithms', score: 84 },
      { name: 'Linear Algebra', score: 80 },
    ],
    growthAreas: [
      { name: 'Statistics', score: 62 },
      { name: 'Calculus', score: 77 },
    ],
  },
  {
    id: 'jasur-karimov',
    name: 'Jasur Karimov',
    year: '2nd Year',
    major: 'Computer Science',
    gpa: 3.2,
    semester: 'Spring 2025',
    overallScore: 71,
    strongest: 'Calculus',
    focusArea: 'Algorithms',
    skills: [
      { axis: 'Algorithms', score: 58 },
      { axis: 'Data Structures', score: 66 },
      { axis: 'Calculus', score: 81 },
      { axis: 'Linear Algebra', score: 74 },
      { axis: 'Statistics', score: 69 },
      { axis: 'Geometry', score: 78 },
    ],
    narrative: {
      text: 'Jasur shows encouraging mathematical intuition but needs structured support on algorithmic problem decomposition and time complexity reasoning.',
    },
    topicBreakdown: [
      {
        subject: 'Algorithms',
        score: 58,
        topics: [
          { name: 'Sorting', score: 62 },
          { name: 'Complexity Analysis', score: 54 },
        ],
      },
      {
        subject: 'Calculus',
        score: 81,
        topics: [
          { name: 'Differentiation', score: 84 },
          { name: 'Integration', score: 79 },
        ],
      },
    ],
    strengths: [
      { name: 'Calculus', score: 81 },
      { name: 'Geometry', score: 78 },
    ],
    growthAreas: [
      { name: 'Algorithms', score: 58 },
      { name: 'Data Structures', score: 66 },
    ],
  },
];

export const demoMatches: JobMatchResult[] = [
  {
    studentId: 'aziz-tashmatov',
    rank: 1,
    name: 'Aziz Tashmatov',
    year: '3rd Year',
    gpa: 3.9,
    matchScore: 94,
    explanation: '4 of 4 required skill dimensions in verified top quartile',
  },
  {
    studentId: 'malika-rashidova',
    rank: 2,
    name: 'Malika Rashidova',
    year: '4th Year',
    gpa: 3.7,
    matchScore: 81,
    explanation: '3 of 4 required skill dimensions in verified top quartile',
  },
  {
    studentId: 'jasur-karimov',
    rank: 3,
    name: 'Jasur Karimov',
    year: '2nd Year',
    gpa: 3.2,
    matchScore: 74,
    explanation: '2 of 4 required skill dimensions in verified top quartile',
  },
];
