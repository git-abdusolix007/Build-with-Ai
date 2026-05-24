import { FormEvent, useState } from 'react';
import { matchJobs } from '../api';
import { demoMatches } from '../demoData';
import { JobMatchResult } from '../types';
import Sidebar from '../components/Sidebar';
import TopBar from '../components/TopBar';
import StudentMatchCard from '../components/StudentMatchCard';

export default function CareerPage() {
  const [jobDescription, setJobDescription] = useState('');
  const [yearFilter, setYearFilter] = useState('All');
  const [minGpa, setMinGpa] = useState(3.0);
  const [results, setResults] = useState<JobMatchResult[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [demoMode, setDemoMode] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      const matches = await matchJobs({
        job_description: jobDescription,
        year_filter: yearFilter,
        min_gpa: minGpa,
      });
      setResults(matches);
    } catch {
      setDemoMode(true);
      setResults(demoMatches);
      setError('Matching API unavailable. Showing demo matches.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="bg-surface text-on-surface font-body-md antialiased flex">
      <Sidebar active="career" />
      <TopBar title="Find Matching Students" />

      <main className="ml-[260px] mt-16 p-xl w-full max-w-[1440px] mx-auto min-h-screen">
        <div className="flex justify-between items-end mb-lg">
          <h2 className="font-headline-lg text-headline-lg text-on-surface">Find Matching Students</h2>
        </div>

        {demoMode && (
          <div className="mb-md rounded-lg bg-amber-100 text-amber-900 px-md py-sm font-body-sm text-body-sm">
            Demo mode: API unavailable, showing seed data.
          </div>
        )}

        {error && <div className="mb-md rounded-lg bg-error-container text-on-error-container px-md py-sm">{error}</div>}

        <form className="bg-surface-container-lowest card-border rounded-lg p-lg shadow-level-1 mb-xl" onSubmit={handleSubmit}>
          <label className="block font-label-md text-label-md text-on-surface mb-sm" htmlFor="job-desc">
            Job Description & Requirements
          </label>
          <textarea
            id="job-desc"
            className="w-full h-[180px] p-4 border border-outline-variant rounded bg-surface focus:border-primary focus:border-2 focus:ring-0 outline-none transition-all font-body-md text-body-md text-on-surface resize-none"
            placeholder="Paste job description or requirements here. Natural language is fine - AI will identify the relevant skill dimensions automatically."
            value={jobDescription}
            onChange={(e) => setJobDescription(e.target.value)}
          />

          <div className="grid grid-cols-1 md:grid-cols-2 gap-lg mt-lg mb-lg">
            <div className="flex flex-col">
              <label className="font-label-md text-label-md text-on-surface mb-sm">Year</label>
              <select
                className="p-3 border border-outline-variant rounded bg-surface font-body-md text-body-md text-on-surface focus:border-primary outline-none h-12"
                value={yearFilter}
                onChange={(e) => setYearFilter(e.target.value)}
              >
                <option>All</option>
                <option>1st Year</option>
                <option>2nd Year</option>
                <option>3rd Year</option>
                <option>4th Year</option>
              </select>
            </div>

            <div className="flex flex-col">
              <label className="font-label-md text-label-md text-on-surface mb-sm">Min GPA</label>
              <input
                className="p-3 border border-outline-variant rounded bg-surface font-body-md text-body-md text-on-surface focus:border-primary outline-none h-12"
                step="0.1"
                type="number"
                value={minGpa}
                onChange={(e) => setMinGpa(Number(e.target.value))}
              />
            </div>
          </div>

          <button
            className="w-full bg-primary text-on-primary font-label-md text-label-md h-12 rounded hover:bg-surface-tint transition-colors flex items-center justify-center gap-2"
            type="submit"
            disabled={loading}
          >
            {loading ? (
              <>
                <span className="inline-block h-4 w-4 animate-spin rounded-full border-2 border-on-primary border-t-transparent" />
                Searching...
              </>
            ) : (
              <>
                <span className="material-symbols-outlined">auto_awesome</span>
                Find Matches
              </>
            )}
          </button>
        </form>

        <div>
          <h3 className="font-headline-md text-headline-md text-on-surface mb-lg">
            Results - {results.length} students matched
          </h3>
          {loading ? (
            <div className="space-y-md">
              <div className="animate-pulse h-24 bg-surface-container-high rounded-lg" />
              <div className="animate-pulse h-24 bg-surface-container-high rounded-lg" />
              <div className="animate-pulse h-24 bg-surface-container-high rounded-lg" />
            </div>
          ) : (
            <div className="flex flex-col gap-md">
              {(results || []).map((result) => (
                <StudentMatchCard key={result.studentId} result={result} />
              ))}
              {!results.length && !loading && (
                <div className="rounded-lg bg-surface-container-low p-md text-on-surface-variant font-body-sm text-body-sm">
                  No matches yet. Add a job description and run matching.
                </div>
              )}
            </div>
          )}
        </div>
      </main>
    </div>
  );
}
