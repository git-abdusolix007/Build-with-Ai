import { useEffect, useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  PolarAngleAxis,
  PolarGrid,
  Radar,
  RadarChart,
  ResponsiveContainer,
} from 'recharts';
import { getStudent } from '../api';
import { demoStudents } from '../demoData';
import { Student } from '../types';

export default function ReportPage() {
  const { studentId = '1' } = useParams();
  const [student, setStudent] = useState<Student | null>(null);
  const [loading, setLoading] = useState(true);
  const [demoMode, setDemoMode] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    const fallbackIndex = Number(studentId);
    const fallbackStudent =
      demoStudents.find((s) => s.id === studentId) ||
      (Number.isInteger(fallbackIndex) && fallbackIndex > 0 ? demoStudents[fallbackIndex - 1] : undefined) ||
      demoStudents[0];

    async function load() {
      setLoading(true);
      try {
        const data = await getStudent(studentId);
        if (!cancelled) setStudent(data);
      } catch {
        if (!cancelled) {
          setStudent(fallbackStudent);
          setDemoMode(true);
          setError('Report API unavailable. Showing demo report.');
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

  const monthYear = useMemo(() => {
    const now = new Date();
    return now.toLocaleString('en-US', { month: 'long', year: 'numeric' });
  }, []);

  if (loading || !student) {
    return (
      <div className="min-h-screen bg-surface flex items-center justify-center">
        <div className="animate-pulse h-[600px] w-full max-w-[680px] bg-surface-container-high rounded-xl" />
      </div>
    );
  }

  return (
    <div className="font-sans text-on-surface antialiased bg-slate-200 min-h-screen py-xl">
      <button
        className="hide-on-print fixed bottom-6 right-6 bg-primary text-on-primary rounded-full shadow-level-2 px-lg py-md flex items-center gap-sm"
        onClick={() => window.print()}
      >
        <span className="material-symbols-outlined">print</span>
        Print
      </button>

      <div className="print-document bg-surface-container-lowest max-w-[680px] mx-auto shadow-level-2 min-h-[1056px] flex flex-col">
        <header className="w-full max-w-[680px] mx-auto pt-xl bg-surface-container-lowest">
          <div className="flex justify-between items-center px-xl py-lg w-full max-w-[680px] mx-auto">
            <div className="font-display text-display text-primary">SkillPrint</div>
            <div className="flex gap-md items-center">
              <div className="w-12 h-12 rounded-sm border border-outline-variant bg-surface-container-high grid place-items-center">
                <span className="material-symbols-outlined text-on-surface-variant text-[20px]">qr_code_2</span>
              </div>
            </div>
          </div>
        </header>

        <main className="flex-grow px-xl py-lg flex flex-col gap-xl">
          {demoMode && (
            <div className="rounded-lg bg-amber-100 text-amber-900 px-md py-sm font-body-sm text-body-sm">
              Demo mode: API unavailable, showing seed data.
            </div>
          )}

          {error && <div className="rounded-lg bg-error-container text-on-error-container px-md py-sm">{error}</div>}

          <section className="text-center border-b border-primary pb-lg mb-md">
            <h2 className="font-label-md text-label-md text-secondary uppercase tracking-wider mb-sm">
              Verified Academic Skill Profile
            </h2>
            <h1 className="font-display text-display text-on-surface mb-xs">{student.name}</h1>
            <p className="font-body-md text-body-md text-on-surface-variant mb-xs">
              New Uzbekistan University - {student?.major || 'Computer Science'}, {student?.year || 'Unknown Year'}
            </p>
            <p className="font-body-sm text-body-sm text-secondary">{monthYear}</p>
          </section>

          <section className="flex flex-col items-center justify-center py-md">
            <div className="relative w-full h-[280px] flex items-center justify-center">
              {(student?.skills || []).length > 0 ? (
                <ResponsiveContainer width="100%" height="100%">
                  <RadarChart data={student?.skills || []} outerRadius="70%">
                    <PolarGrid stroke="#e0e3e5" />
                    <PolarAngleAxis dataKey="axis" tick={{ fill: '#505f76', fontSize: 11 }} />
                    <Radar
                      dataKey="score"
                      fill="#0f6e56"
                      fillOpacity={0.2}
                      stroke="#0f6e56"
                      strokeWidth={1.5}
                      animationDuration={800}
                    />
                  </RadarChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-full w-full grid place-items-center text-on-surface-variant font-body-sm text-body-sm">
                  No radar data available.
                </div>
              )}
            </div>
          </section>

          <section>
            <h3 className="font-headline-md text-headline-md text-on-surface mb-md pb-xs border-b border-outline-variant">
              Verified Strengths
            </h3>
            <div className="flex flex-col gap-md">
              {(student?.strengths || []).map((item) => (
                <div key={item.name} className="flex items-center justify-between">
                  <div className="flex items-center gap-sm flex-1">
                    <div className="w-2 h-2 rounded-full bg-primary-container" />
                    <span className="font-label-md text-label-md text-on-surface">{item.name}</span>
                  </div>
                  <div className="flex items-center gap-md w-1/3">
                    <div className="flex-1 h-2 bg-surface-container-high rounded-full overflow-hidden">
                      <div className="h-full bg-primary-container" style={{ width: `${item.score}%` }} />
                    </div>
                    <span className="font-label-md text-label-md text-primary-container w-8 text-right">{item.score}</span>
                  </div>
                </div>
              ))}
              {!student?.strengths?.length && (
                <p className="font-body-sm text-body-sm text-on-surface-variant">No strengths data available.</p>
              )}
            </div>
          </section>

          <section className="mt-md">
            <h3 className="font-headline-md text-headline-md text-on-surface mb-md pb-xs border-b border-outline-variant">
              Growth Areas
            </h3>
            <div className="flex flex-col gap-md">
              {(student?.growthAreas || []).map((item) => (
                <div key={item.name} className="flex items-center justify-between">
                  <div className="flex items-center gap-sm flex-1">
                    <div className="w-2 h-2 rounded-full bg-tertiary-container" />
                    <span className="font-label-md text-label-md text-on-surface">{item.name}</span>
                  </div>
                  <div className="flex items-center gap-md w-1/3">
                    <div className="flex-1 h-2 bg-surface-container-high rounded-full overflow-hidden">
                      <div className="h-full bg-tertiary-container" style={{ width: `${item.score}%` }} />
                    </div>
                    <span className="font-label-md text-label-md text-tertiary-container w-8 text-right">{item.score}</span>
                  </div>
                </div>
              ))}
              {!student?.growthAreas?.length && (
                <p className="font-body-sm text-body-sm text-on-surface-variant">No growth area data available.</p>
              )}
            </div>
          </section>
        </main>

        <footer className="w-full max-w-[680px] mx-auto border-t border-outline-variant bg-surface-container-lowest flex flex-col mt-auto text-center border-b-4 border-b-primary pb-0">
          <div className="flex flex-col gap-sm px-xl py-lg">
            <p className="font-body-sm text-body-sm text-secondary italic">
              This profile is generated from verified exam performance data.
            </p>
            <div className="flex justify-center gap-md">
              <a className="font-label-sm text-label-sm text-secondary hover:text-primary transition-all" href="#">
                Verification Portal
              </a>
              <a className="font-label-sm text-label-sm text-secondary hover:text-primary transition-all" href="#">
                Privacy Policy
              </a>
              <a className="font-label-sm text-label-sm text-secondary hover:text-primary transition-all" href="#">
                Institutional Standards
              </a>
            </div>
            <p className="font-body-sm text-body-sm text-secondary mt-sm">
              Verified Academic Skill Report (c) 2024 SkillPrint. This document is an official record of institutional assessment.
            </p>
          </div>
        </footer>
      </div>
    </div>
  );
}
