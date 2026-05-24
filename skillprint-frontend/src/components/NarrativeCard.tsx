import { useEffect, useState } from 'react';

interface NarrativeCardProps {
  narrative?: string;
  onGenerate: () => Promise<string>;
}

export default function NarrativeCard({ narrative, onGenerate }: NarrativeCardProps) {
  const [text, setText] = useState(narrative || '');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function run() {
      if (narrative) {
        setText(narrative);
        return;
      }
      setLoading(true);
      setError(null);
      try {
        const generated = await onGenerate();
        if (!cancelled) setText(generated || 'Narrative is not available yet.');
      } catch (err) {
        if (!cancelled) {
          setError('Unable to generate learning narrative.');
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void run();
    return () => {
      cancelled = true;
    };
  }, [narrative, onGenerate]);

  return (
    <div className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border border-l-4 border-l-primary p-lg">
      <div className="flex items-center gap-sm mb-md">
        <span className="material-symbols-outlined text-primary">psychology</span>
        <h2 className="font-headline-md text-headline-md text-on-surface">Learning Profile</h2>
      </div>

      {loading ? (
        <div className="space-y-2">
          <div className="animate-pulse h-4 bg-surface-variant rounded" />
          <div className="animate-pulse h-4 bg-surface-variant rounded" />
          <div className="animate-pulse h-4 bg-surface-variant rounded w-2/3" />
        </div>
      ) : error ? (
        <p className="font-body-md text-body-md text-error">{error}</p>
      ) : (
        <p className="font-body-md text-body-md text-secondary leading-relaxed">
          {text || 'Narrative is not available yet.'}
        </p>
      )}
    </div>
  );
}
