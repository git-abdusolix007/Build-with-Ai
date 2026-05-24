export interface SkillProfile {
  axis: string;
  score: number;
  subject?: string;
  topic?: string;
}

export interface LearningNarrative {
  text: string;
  generatedAt?: string;
}

export interface TopicBreakdownItem {
  subject: string;
  score: number;
  topics: Array<{ name: string; score: number }>;
}

export interface Student {
  id: string;
  name: string;
  year: string;
  major: string;
  gpa: number;
  semester: string;
  overallScore: number;
  strongest: string;
  focusArea: string;
  profileImage?: string;
  skills: SkillProfile[];
  narrative?: LearningNarrative;
  topicBreakdown: TopicBreakdownItem[];
  strengths: Array<{ name: string; score: number }>;
  growthAreas: Array<{ name: string; score: number }>;
}

export interface Exam {
  id: number;
  title: string;
  questionCount: number;
}

export interface Question {
  id: number;
  order: number;
  text: string;
  subject: string;
  topic: string;
  bloomLevel: string;
  maxScore?: number;
}

export interface TagResponse {
  tags: Array<{
    label: string;
    category: 'subject' | 'topic' | 'bloom' | 'skill';
  }>;
}

export interface ExamScore {
  studentId: string;
  studentName: string;
  questionId: number;
  score: number;
}

export interface UploadResult {
  success: boolean;
  message: string;
  rowsProcessed: number;
  studentsUpdated?: number;
  scoresCreated?: number;
  errors?: string[];
}

export interface HeatmapRow {
  topic: string;
  avgScore: number;
  questionCount: number;
}

export interface JobMatchResult {
  studentId: string;
  rank: number;
  name: string;
  year: string;
  gpa: number;
  matchScore: number;
  explanation: string;
}

export interface ApiExam {
  id: number;
  professor_id: number;
  title: string;
  subject: string;
  created_at: string;
  question_count: number;
}

export interface ApiQuestion {
  id: number;
  exam_id: number;
  text: string;
  subject_tag: string;
  topic_tag: string;
  subtopic_tag: string;
  bloom_level: string;
  max_score: number;
}

export interface ApiTagResponse {
  subject: string;
  topic: string;
  subtopic: string;
  bloom_level: string;
}

export interface ApiUploadResult {
  students_updated: number;
  scores_created: number;
  errors: string[];
}

export interface ApiHeatmapRow {
  topic: string;
  avg_score: number;
  question_count: number;
}

export interface ApiSkillProfile {
  id: number;
  student_id: number;
  subject: string;
  topic: string;
  avg_score: number;
  bloom_recall_avg: number | null;
  bloom_apply_avg: number | null;
  bloom_analyse_avg: number | null;
  exam_count: number;
  updated_at: string;
}

export interface ApiStudentSummary {
  id: number;
  name: string;
  email: string;
  year: number;
  gpa: number;
}

export interface ApiNarrative {
  id: number;
  student_id: number;
  text: string;
  created_at: string;
}

export interface ApiStudentDetail {
  student: ApiStudentSummary;
  skill_profiles: ApiSkillProfile[];
  latest_narrative: ApiNarrative | null;
}

export interface ApiNarrativeResponse {
  text: string;
}

export interface ApiJobMatchResult {
  student_id: number;
  name: string;
  year: number;
  gpa: number;
  match_score: number;
  explanation: string;
}
