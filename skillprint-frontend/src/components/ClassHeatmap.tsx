import { HeatmapRow } from '../types';

interface ClassHeatmapProps {
  rows?: HeatmapRow[] | null;
  loading?: boolean;
  error?: string | null;
}

export default function ClassHeatmap({ rows, loading, error }: ClassHeatmapProps) {
  if (loading) {
    return <div className="animate-pulse h-32 bg-surface-container-high rounded-xl" />;
  }

  if (error) {
    return <div className="rounded-lg bg-error-container text-on-error-container p-md">{error}</div>;
  }

  const safeRows = rows || [];

  if (!safeRows.length) {
    return (
      <div className="rounded-xl bg-surface-container-low p-md text-on-surface-variant font-body-sm text-body-sm">
        No heatmap data available yet.
      </div>
    );
  }

  return (
    <div className="bg-surface-container-lowest rounded-xl card-border p-md shadow-level-1 overflow-x-auto">
      <h3 className="font-headline-md text-headline-md text-on-surface mb-md">Class Heatmap</h3>
      <table className="w-full text-left">
        <thead>
          <tr className="font-label-sm text-label-sm text-secondary">
            <th className="pb-sm">Topic</th>
            <th className="pb-sm">Avg Score</th>
            <th className="pb-sm">Questions</th>
          </tr>
        </thead>
        <tbody>
          {safeRows.map((row) => (
            <tr key={`${row.topic}-${row.questionCount}`} className="border-t border-outline-variant/60">
              <td className="py-sm font-body-sm text-body-sm text-on-surface">{row.topic}</td>
              <td className="py-sm font-body-sm text-body-sm text-on-surface-variant">{row.avgScore}%</td>
              <td className="py-sm font-body-sm text-body-sm text-on-surface-variant">{row.questionCount}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
