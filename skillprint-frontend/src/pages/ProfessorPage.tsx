import { useEffect, useMemo, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  addQuestion,
  getExam,
  getExamHeatmap,
  getExamQuestions,
  tagQuestion,
  uploadScores,
} from '../api';
import { demoExam, demoQuestions, demoTagResponse } from '../demoData';
import { HeatmapRow, Question } from '../types';
import Sidebar from '../components/Sidebar';
import TopBar from '../components/TopBar';
import QuestionCard from '../components/QuestionCard';
import TagBadge from '../components/TagBadge';
import CSVUpload from '../components/CSVUpload';
import ClassHeatmap from '../components/ClassHeatmap';

function mapTagVariant(category: string, label: string) {
  if (category === 'subject') return 'subject';
  if (category === 'topic') return 'topic';
  if (label === 'Apply' || label === 'Analyze' || label === 'Analyse') return 'bloom-apply';
  if (label === 'Evaluate') return 'bloom-evaluate';
  if (label === 'Create') return 'bloom-create';
  return 'bloom-default';
}

export default function ProfessorPage() {
  const [searchParams] = useSearchParams();
  const examId = useMemo(() => {
    const parsed = Number(searchParams.get('examId') || '1');
    return Number.isFinite(parsed) && parsed > 0 ? parsed : 1;
  }, [searchParams]);

  const [examTitle, setExamTitle] = useState('');
  const [questionCount, setQuestionCount] = useState(0);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [demoMode, setDemoMode] = useState(false);

  const [questionText, setQuestionText] = useState('');
  const [tagging, setTagging] = useState(false);
  const [tags, setTags] = useState(demoTagResponse.tags);

  const [uploadMessage, setUploadMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const [heatmapRows, setHeatmapRows] = useState<HeatmapRow[]>([]);
  const [heatmapLoading, setHeatmapLoading] = useState(true);
  const [heatmapError, setHeatmapError] = useState<string | null>(null);

  const debounceRef = useRef<number | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setLoading(true);
      setError(null);
      try {
        const [exam, questionList] = await Promise.all([getExam(examId), getExamQuestions(examId)]);
        if (cancelled) return;
        setExamTitle(exam.title);
        setQuestionCount(exam.questionCount);
        setQuestions(questionList);
      } catch {
        if (cancelled) return;
        setDemoMode(true);
        setExamTitle(demoExam.title);
        setQuestionCount(demoExam.questionCount);
        setQuestions(demoQuestions);
        setError('API unavailable. Showing demo data.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    async function loadHeatmap() {
      setHeatmapLoading(true);
      try {
        const rows = await getExamHeatmap(examId);
        if (!cancelled) setHeatmapRows(rows);
      } catch {
        if (!cancelled) {
          setHeatmapRows([]);
          setHeatmapError('Heatmap unavailable right now.');
        }
      } finally {
        if (!cancelled) setHeatmapLoading(false);
      }
    }

    void load();
    void loadHeatmap();

    return () => {
      cancelled = true;
    };
  }, [examId]);

  useEffect(() => {
    if (debounceRef.current) window.clearTimeout(debounceRef.current);

    if (questionText.trim().length < 15) {
      setTags([]);
      setTagging(false);
      return;
    }

    debounceRef.current = window.setTimeout(async () => {
      setTagging(true);
      try {
        const response = await tagQuestion(questionText.trim());
        setTags(response.tags);
      } catch {
        setDemoMode(true);
        setTags(demoTagResponse.tags);
      } finally {
        setTagging(false);
      }
    }, 800);

    return () => {
      if (debounceRef.current) window.clearTimeout(debounceRef.current);
    };
  }, [questionText]);

  const groupedTags = useMemo(() => (tags || []).slice(0, 3), [tags]);

  async function handleAddQuestion() {
    if (questionText.trim().length < 15) return;

    const nextQuestion: Question = {
      id: Date.now(),
      order: questions.length + 1,
      text: questionText.trim(),
      subject: tags.find((tag) => tag.category === 'subject')?.label || 'General',
      topic: tags.find((tag) => tag.category === 'topic')?.label || 'New Topic',
      bloomLevel: tags.find((tag) => tag.category === 'bloom')?.label || 'Understand',
    };

    try {
      const created = await addQuestion(examId, nextQuestion);
      setQuestions((prev) => [...(prev || []), { ...created, order: (prev?.length || 0) + 1 }]);
      setQuestionCount((prev) => prev + 1);
      setQuestionText('');
      setTags([]);
    } catch {
      setDemoMode(true);
      setQuestions((prev) => [...(prev || []), nextQuestion]);
      setQuestionCount((prev) => prev + 1);
      setQuestionText('');
      setTags([]);
    }
  }

  async function handleUpload(file: File) {
    try {
      const result = await uploadScores(examId, file);
      const hasWarnings = (result.errors || []).length > 0;
      setUploadMessage({
        type: hasWarnings ? 'error' : 'success',
        text: hasWarnings
          ? `Uploaded with warnings: ${(result.errors || []).slice(0, 2).join(' | ')}`
          : result.message || 'Scores uploaded successfully.',
      });
    } catch {
      setDemoMode(true);
      setUploadMessage({ type: 'error', text: 'Upload failed in live mode. Demo mode active.' });
    }
  }

  return (
    <div className="bg-background text-on-background min-h-screen">
      <Sidebar active="professor" />
      <TopBar title="Exam Builder Pro" />

      <main className="ml-sidebar_width mt-16 p-xl">
        <div className="max-w-[1440px] mx-auto grid grid-cols-12 gap-gutter">
          <section className="col-span-12 lg:col-span-5 flex flex-col">
            <h1 className="font-headline-lg text-headline-lg text-on-background mb-lg">Exam Questions</h1>

            {demoMode && (
              <div className="mb-md rounded-lg bg-amber-100 text-amber-900 px-md py-sm font-body-sm text-body-sm">
                Demo mode: API unavailable, showing seed data.
              </div>
            )}

            {loading ? (
              <div className="space-y-md">
                <div className="animate-pulse h-24 bg-surface-container-high rounded-xl" />
                <div className="animate-pulse h-24 bg-surface-container-high rounded-xl" />
                <div className="animate-pulse h-24 bg-surface-container-high rounded-xl" />
              </div>
            ) : (
              <>
                <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-lg mb-lg shadow-level-1 flex flex-col justify-between">
                  <div>
                    <h2 className="font-headline-md text-headline-md text-on-surface">{examTitle}</h2>
                    <p className="font-body-md text-body-md text-on-surface-variant mt-sm">{questionCount} questions added</p>
                  </div>
                </div>

                {error && (
                  <div className="mb-md rounded-lg bg-error-container text-on-error-container px-md py-sm font-body-sm text-body-sm">
                    {error}
                  </div>
                )}

                <div className="flex-1 overflow-y-auto pr-2 space-y-md">
                  {(questions || []).map((question) => (
                    <QuestionCard key={question.id} question={question} />
                  ))}
                  {!questions.length && (
                    <div className="rounded-lg bg-surface-container-low p-md text-on-surface-variant font-body-sm text-body-sm">
                      No questions found for this exam.
                    </div>
                  )}
                </div>
              </>
            )}

            <button
              className="mt-lg w-full h-[48px] bg-primary text-on-primary font-label-md text-label-md rounded-xl flex items-center justify-center gap-2 hover:bg-surface-tint transition-colors shadow-sm"
              onClick={handleAddQuestion}
            >
              <span className="material-symbols-outlined text-[20px]">add_circle</span>
              Add Question
            </button>
          </section>

          <section className="col-span-12 lg:col-span-7 flex flex-col bg-surface-container-lowest border border-outline-variant rounded-xl p-xl shadow-level-1 h-fit">
            <h2 className="font-headline-md text-headline-md text-on-surface mb-md">New Question</h2>
            <div className="relative">
              <label className="sr-only" htmlFor="question-input">
                Question Text
              </label>
              <textarea
                id="question-input"
                className="w-full bg-surface p-md rounded-xl border border-outline-variant font-body-md text-body-md text-on-surface focus:border-primary focus:ring-1 focus:ring-primary outline-none resize-none transition-colors placeholder:text-on-surface-variant/60"
                placeholder="Type or paste your exam question here..."
                rows={4}
                value={questionText}
                onChange={(e) => setQuestionText(e.target.value)}
              />
              <div className="absolute bottom-3 right-3 flex items-center gap-1 bg-surface-container-lowest border border-outline-variant rounded-md px-2 py-1 shadow-sm">
                <button className="p-1 text-on-surface-variant hover:text-primary rounded" type="button">
                  <span className="material-symbols-outlined text-[18px]">format_bold</span>
                </button>
                <button className="p-1 text-on-surface-variant hover:text-primary rounded" type="button">
                  <span className="material-symbols-outlined text-[18px]">format_italic</span>
                </button>
                <button className="p-1 text-on-surface-variant hover:text-primary rounded" type="button">
                  <span className="material-symbols-outlined text-[18px]">functions</span>
                </button>
              </div>
            </div>

            <div className="mt-lg">
              <span className="font-label-md text-label-md text-on-surface-variant mb-sm block flex items-center gap-1">
                <span className="material-symbols-outlined text-[16px] text-primary">auto_awesome</span>
                AI-Detected Skills
              </span>
              <div className="flex gap-2">
                {tagging ? (
                  <>
                    <div className="animate-pulse h-[28px] w-24 bg-surface-variant rounded-full" />
                    <div className="animate-pulse h-[28px] w-32 bg-surface-variant rounded-full" />
                    <div className="animate-pulse h-[28px] w-20 bg-surface-variant rounded-full" />
                  </>
                ) : (
                  (groupedTags || []).map((tag, index) => (
                    <TagBadge key={`${tag.label}-${index}`} label={tag.label} variant={mapTagVariant(tag.category, tag.label)} />
                  ))
                )}
              </div>
            </div>

            <div className="mt-xl flex items-center gap-lg">
              <button className="h-[40px] px-lg bg-primary text-on-primary font-label-md text-label-md rounded-xl hover:bg-surface-tint transition-colors shadow-sm" type="button">
                Confirm Tags
              </button>
              <button
                className="font-label-md text-label-md text-secondary hover:text-on-surface transition-colors cursor-pointer"
                onClick={() => {
                  setQuestionText('');
                  setTags([]);
                }}
                type="button"
              >
                Clear
              </button>
            </div>

            <hr className="my-xl border-t border-outline-variant/60" />

            {uploadMessage && (
              <div
                className={`mb-md rounded-lg px-md py-sm font-body-sm text-body-sm ${
                  uploadMessage.type === 'success'
                    ? 'bg-primary-container/20 text-primary'
                    : 'bg-error-container text-on-error-container'
                }`}
              >
                {uploadMessage.text}
              </div>
            )}

            <CSVUpload onUpload={handleUpload} />

            <div className="mt-xl">
              <ClassHeatmap rows={heatmapRows} loading={heatmapLoading} error={heatmapError} />
            </div>
          </section>
        </div>
      </main>
    </div>
  );
}
