import axios from 'axios';
import {
  ApiExam,
  ApiHeatmapRow,
  ApiJobMatchResult,
  ApiNarrativeResponse,
  ApiQuestion,
  ApiStudentDetail,
  ApiStudentSummary,
  ApiTagResponse,
  ApiUploadResult,
  Exam,
  HeatmapRow,
  JobMatchResult,
  Question,
  SkillProfile,
  Student,
  TagResponse,
  TopicBreakdownItem,
  UploadResult,
} from './types';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8000',
});

function yearToLabel(year: number): string {
  if (!year || Number.isNaN(year)) return 'Unknown Year';
  const suffix = year === 1 ? 'st' : year === 2 ? 'nd' : year === 3 ? 'rd' : 'th';
  return `${year}${suffix} Year`;
}

function toStudentModel(detail: ApiStudentDetail): Student {
  const student = detail.student;
  const profiles = detail.skill_profiles || [];
  const skills: SkillProfile[] = profiles.slice(0, 6).map((profile) => ({
    axis: profile.topic,
    score: Math.round((profile.avg_score || 0) * 100),
    subject: profile.subject,
    topic: profile.topic,
  }));

  const grouped = profiles.reduce<Record<string, { total: number; count: number; topics: Array<{ name: string; score: number }> }>>(
    (acc, profile) => {
      const key = profile.subject || 'General';
      if (!acc[key]) {
        acc[key] = { total: 0, count: 0, topics: [] };
      }
      const score = Math.round((profile.avg_score || 0) * 100);
      acc[key].total += score;
      acc[key].count += 1;
      acc[key].topics.push({ name: profile.topic || 'General Topic', score });
      return acc;
    },
    {},
  );

  const topicBreakdown: TopicBreakdownItem[] = Object.entries(grouped).map(([subject, bucket]) => ({
    subject,
    score: bucket.count > 0 ? Math.round(bucket.total / bucket.count) : 0,
    topics: bucket.topics,
  }));

  const rankedProfiles = [...profiles].sort((a, b) => (b.avg_score || 0) - (a.avg_score || 0));
  const strengths = rankedProfiles.slice(0, 5).map((profile) => ({
    name: `${profile.topic}`,
    score: Math.round((profile.avg_score || 0) * 100),
  }));
  const growthAreas = [...rankedProfiles]
    .reverse()
    .slice(0, 3)
    .map((profile) => ({
      name: `${profile.topic}`,
      score: Math.round((profile.avg_score || 0) * 100),
    }));

  const overallScore =
    rankedProfiles.length > 0
      ? Math.round((rankedProfiles.reduce((sum, profile) => sum + (profile.avg_score || 0), 0) / rankedProfiles.length) * 100)
      : 0;

  const strongest = strengths[0]?.name || 'N/A';
  const focusArea = growthAreas[0]?.name || 'N/A';

  return {
    id: String(student.id),
    name: student.name || 'Unknown Student',
    year: yearToLabel(student.year),
    major: 'Computer Science',
    gpa: Number(student.gpa || 0),
    semester: 'Current Term',
    overallScore,
    strongest,
    focusArea,
    skills,
    narrative: detail.latest_narrative?.text
      ? {
          text: detail.latest_narrative.text,
          generatedAt: detail.latest_narrative.created_at,
        }
      : undefined,
    topicBreakdown,
    strengths,
    growthAreas,
  };
}

export async function getExam(examId: number): Promise<Exam> {
  const { data } = await api.get<ApiExam>(`/api/exams/${examId}`);
  return {
    id: data?.id ?? examId,
    title: data?.title ?? 'Untitled Exam',
    questionCount: data?.question_count ?? 0,
  };
}

export async function getExamQuestions(examId: number): Promise<Question[]> {
  const { data } = await api.get<ApiQuestion[]>(`/api/exams/${examId}/questions`);
  return (data || []).map((question, index) => ({
    id: question.id,
    order: index + 1,
    text: question.text,
    subject: question.subject_tag,
    topic: question.topic_tag,
    bloomLevel: question.bloom_level,
    maxScore: question.max_score,
  }));
}

export async function tagQuestion(text: string): Promise<TagResponse> {
  const { data } = await api.post<ApiTagResponse>('/api/questions/tag', { question_text: text });
  return {
    tags: [
      { label: data?.subject || 'General', category: 'subject' },
      { label: data?.topic || 'General Topic', category: 'topic' },
      { label: data?.bloom_level || 'Understand', category: 'bloom' },
    ],
  };
}

export async function addQuestion(examId: number, question: Partial<Question>): Promise<Question> {
  const payload = {
    text: question.text || '',
    subject_tag: question.subject || 'General',
    topic_tag: question.topic || 'General Topic',
    subtopic_tag: question.topic || 'General Subtopic',
    bloom_level: question.bloomLevel || 'Understand',
    max_score: question.maxScore || 10,
  };
  const { data } = await api.post<ApiQuestion>(`/api/exams/${examId}/questions`, payload);
  return {
    id: data.id,
    order: question.order || data.id,
    text: data.text,
    subject: data.subject_tag,
    topic: data.topic_tag,
    bloomLevel: data.bloom_level,
    maxScore: data.max_score,
  };
}

export async function uploadScores(examId: number, file: File): Promise<UploadResult> {
  const formData = new FormData();
  formData.append('file', file);
  const { data } = await api.post<ApiUploadResult>(`/api/exams/${examId}/upload-scores`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return {
    success: (data?.errors || []).length === 0,
    message: (data?.errors || []).length === 0 ? 'Scores uploaded successfully.' : 'Upload completed with warnings.',
    rowsProcessed: data?.scores_created || 0,
    studentsUpdated: data?.students_updated || 0,
    scoresCreated: data?.scores_created || 0,
    errors: data?.errors || [],
  };
}

export async function getExamHeatmap(examId: number): Promise<HeatmapRow[]> {
  const { data } = await api.get<ApiHeatmapRow[]>(`/api/exams/${examId}/heatmap`);
  return (data || []).map((row) => ({
    topic: row.topic,
    avgScore: Math.round((row.avg_score || 0) * 100),
    questionCount: row.question_count || 0,
  }));
}

export async function getStudent(studentId: string): Promise<Student> {
  const normalizedId = Number(studentId);
  const { data } = await api.get<ApiStudentDetail>(`/api/students/${Number.isNaN(normalizedId) ? studentId : normalizedId}`);
  return toStudentModel(data);
}

export async function generateNarrative(studentId: string): Promise<{ narrative: string }> {
  const normalizedId = Number(studentId);
  const { data } = await api.post<ApiNarrativeResponse>(`/api/students/${Number.isNaN(normalizedId) ? studentId : normalizedId}/narrative`);
  return { narrative: data?.text || '' };
}

export async function matchJobs(payload: {
  job_description: string;
  year_filter?: string;
  min_gpa?: number;
}): Promise<JobMatchResult[]> {
  const { data } = await api.post<ApiJobMatchResult[]>('/api/jobs/match', payload);
  return (data || []).map((result, index) => ({
    studentId: String(result.student_id),
    rank: index + 1,
    name: result.name || 'Unknown Student',
    year: yearToLabel(result.year),
    gpa: Number(result.gpa || 0),
    matchScore: Number(result.match_score || 0),
    explanation: result.explanation || 'Ranked from verified skill profile averages.',
  }));
}

export async function listStudents(): Promise<Student[]> {
  const { data } = await api.get<ApiStudentSummary[]>('/api/students');
  return (data || []).map((student) => ({
    id: String(student.id),
    name: student.name,
    year: yearToLabel(student.year),
    major: 'Computer Science',
    gpa: Number(student.gpa || 0),
    semester: 'Current Term',
    overallScore: 0,
    strongest: 'N/A',
    focusArea: 'N/A',
    skills: [],
    topicBreakdown: [],
    strengths: [],
    growthAreas: [],
  }));
}

export default api;
