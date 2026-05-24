import { Link } from 'react-router-dom';
import { JobMatchResult } from '../types';

interface StudentMatchCardProps {
  result: JobMatchResult;
}

function scoreBadge(score: number) {
  if (score >= 90) return 'bg-primary-fixed text-on-primary-fixed';
  if (score >= 80) return 'bg-secondary-fixed text-on-secondary-fixed';
  if (score >= 70) return 'bg-error-container text-on-error-container';
  return 'bg-surface-variant text-on-surface-variant';
}

function accent(score: number) {
  if (score >= 90) return 'bg-surface-tint';
  if (score >= 80) return 'bg-secondary-fixed';
  if (score >= 70) return 'bg-error-container';
  return 'bg-surface-variant';
}

export default function StudentMatchCard({ result }: StudentMatchCardProps) {
  const safeScore = Number(result?.matchScore || 0);
  const safeGpa = Number(result?.gpa || 0);

  return (
    <div className="bg-surface-container-lowest card-border rounded-lg p-md shadow-level-1 hover:shadow-level-2 transition-shadow flex items-center justify-between group cursor-pointer relative overflow-hidden">
      <div className={`absolute left-0 top-0 bottom-0 w-1 ${accent(safeScore)}`} />
      <div className="flex items-center gap-lg ml-xs">
        <div className="w-10 h-10 rounded-full bg-surface-container-low flex items-center justify-center font-headline-md text-headline-md text-primary font-bold">
          {result?.rank || '-'}
        </div>
        <div>
          <div className="flex items-center gap-3 mb-1">
            <span className="font-label-md text-label-md text-on-surface font-bold">{result?.name || 'Unknown Student'}</span>
            <span className="bg-surface-variant text-on-surface-variant px-2 py-0.5 rounded-full font-label-sm text-label-sm">
              {result?.year || 'N/A'}
            </span>
            <span className="bg-surface-container-low text-on-surface-variant px-2 py-0.5 rounded-full font-label-sm text-label-sm">
              GPA {safeGpa.toFixed(1)}
            </span>
            <span className={`${scoreBadge(safeScore)} px-2 py-0.5 rounded-full font-label-sm text-label-sm`}>
              {safeScore}% match
            </span>
          </div>
          <p className="font-body-sm text-body-sm text-secondary">{result?.explanation || 'No explanation available.'}</p>
        </div>
      </div>

      <Link
        className="font-label-md text-label-md text-primary hover:text-surface-tint transition-colors flex items-center gap-1 opacity-0 group-hover:opacity-100"
        to={`/student/${result?.studentId || '1'}`}
      >
        View Profile <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
      </Link>
    </div>
  );
}
