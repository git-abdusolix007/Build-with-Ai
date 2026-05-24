import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { generateNarrative, getStudent } from '../api';
import { demoStudents } from '../demoData';
import { Student } from '../types';
import TopBar from '../components/TopBar';
import SkillRadar from '../components/SkillRadar';
import NarrativeCard from '../components/NarrativeCard';
import TopicBreakdown from '../components/TopicBreakdown';

export default function StudentPage() {
  const { studentId = '1' } = useParams();
  const [student, setStudent] = useState<Student | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [demoMode, setDemoMode] = useState(false);

  useEffect(() => {
    let cancelled = false;
    const fallbackIndex = Number(studentId);
    const fallbackStudent =
      demoStudents.find((s) => s.id === studentId) ||
      (Number.isInteger(fallbackIndex) && fallbackIndex > 0 ? demoStudents[fallbackIndex - 1] : undefined) ||
      demoStudents[0];

    async function load() {
      setLoading(true);
      setError(null);
      try {
        const data = await getStudent(studentId);
        if (!cancelled) setStudent(data);
      } catch {
        if (!cancelled) {
          setStudent(fallbackStudent);
          setDemoMode(true);
          setError('Student API unavailable. Showing demo profile.');
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void load();

    return () => {
      cancelled = true;
    };
  }, [studentId]);

  const metrics = useMemo(() => {
    if (!student) return null;
    return {
      overallScore: student.overallScore || 0,
      strongest: student.strongest || 'N/A',
      focusArea: student.focusArea || 'N/A',
    };
  }, [student]);

  const handleGenerateNarrative = useCallback(async () => {
    try {
      const response = await generateNarrative(studentId);
      return response.narrative || 'Narrative unavailable.';
    } catch {
      const fallbackIndex = Number(studentId);
      const fallback =
        demoStudents.find((s) => s.id === studentId) ||
        (Number.isInteger(fallbackIndex) && fallbackIndex > 0 ? demoStudents[fallbackIndex - 1] : undefined) ||
        demoStudents[0];
      setDemoMode(true);
      return fallback.narrative?.text || 'Narrative unavailable.';
    }
  }, [studentId]);

  if (loading || !student || !metrics) {
    return (
      <div className="bg-background text-on-background min-h-screen">
        <TopBar title="Student Profile" hasSidebar={false} />
        <main className="pt-24 px-md md:px-xl">
          <div className="animate-pulse h-10 bg-surface-container-high rounded mb-md" />
          <div className="animate-pulse h-64 bg-surface-container-high rounded-xl mb-md" />
          <div className="animate-pulse h-40 bg-surface-container-high rounded-xl" />
        </main>
      </div>
    );
  }

  return (
    <div className="bg-background text-on-background min-h-screen flex flex-col font-body-md text-body-md">
      <TopBar title={student.name} hasSidebar={false} />

      <main className="flex-1 w-full max-w-[1440px] mx-auto px-md md:px-xl py-xl grid grid-cols-1 md:grid-cols-12 gap-lg pt-24">
        <div className="md:col-span-12">
          {demoMode && (
            <div className="mb-md rounded-lg bg-amber-100 text-amber-900 px-md py-sm font-body-sm text-body-sm">
              Demo mode: API unavailable, showing seed data.
            </div>
          )}
          {error && <div className="mb-md rounded-lg bg-error-container text-on-error-container px-md py-sm">{error}</div>}
        </div>

        <div className="md:col-span-12 flex items-center justify-between flex-wrap gap-md">
          <div className="flex items-center gap-lg">
            <h1 className="font-display text-headline-md font-bold text-primary">{student.name}</h1>
            <div className="hidden md:flex items-center gap-sm">
              <span className="font-body-md text-body-md text-secondary border-r border-outline-variant pr-sm">
                {student?.year || 'Unknown Year'} - {student?.major || 'Unknown Program'}
              </span>
              <span className="bg-secondary-container text-on-secondary-container font-label-sm text-label-sm px-sm py-xs rounded-full">
                GPA: {Number(student?.gpa || 0).toFixed(1)}
              </span>
              <span className="bg-surface-container-high text-on-surface font-label-sm text-label-sm px-sm py-xs rounded-full">
                {student?.semester || 'Current Term'}
              </span>
            </div>
          </div>

          <Link
            to={`/report/${student.id}`}
            className="font-label-md text-label-md text-primary border border-primary px-md py-sm rounded-lg hover:bg-surface-container-low transition-colors duration-200 flex items-center gap-xs"
          >
            <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>
              download
            </span>
            Download Report
          </Link>
        </div>

        <div className="md:col-span-7 flex flex-col gap-lg">
          <SkillRadar data={student?.skills || []} />

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-md">
            <div className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border p-md flex flex-col justify-between hover:shadow-level-2 transition-shadow duration-200">
              <span className="font-label-sm text-label-sm text-secondary uppercase tracking-wider mb-sm">Overall Score</span>
              <div className="flex items-end gap-sm">
                <span className="font-display text-headline-lg font-bold text-on-surface">{metrics.overallScore}</span>
                <span className="font-body-sm text-body-sm text-secondary pb-1">/ 100</span>
              </div>
            </div>

            <div className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border p-md flex flex-col justify-between hover:shadow-level-2 transition-shadow duration-200 border-t-2 border-t-primary-fixed">
              <span className="font-label-sm text-label-sm text-secondary uppercase tracking-wider mb-sm">Strongest</span>
              <span className="font-label-md text-label-md text-primary-container">{metrics.strongest}</span>
            </div>

            <div className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border p-md flex flex-col justify-between hover:shadow-level-2 transition-shadow duration-200 border-t-2 border-t-error">
              <span className="font-label-sm text-label-sm text-secondary uppercase tracking-wider mb-sm">Focus Area</span>
              <span className="font-label-md text-label-md text-error">{metrics.focusArea}</span>
            </div>
          </div>
        </div>

        <div className="md:col-span-5 flex flex-col gap-lg">
          <NarrativeCard narrative={student?.narrative?.text} onGenerate={handleGenerateNarrative} />
          <TopicBreakdown data={student?.topicBreakdown || []} />
        </div>
      </main>
    </div>
  );
}
