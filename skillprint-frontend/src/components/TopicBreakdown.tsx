import { useState } from 'react';

interface TopicBreakdownProps {
  data?: Array<{
    subject: string;
    score: number;
    topics: Array<{ name: string; score: number }>;
  }> | null;
}

export default function TopicBreakdown({ data }: TopicBreakdownProps) {
  const [openSubject, setOpenSubject] = useState<string | null>('Geometry');
  const safeData = data || [];

  if (!safeData.length) {
    return (
      <div className="rounded-xl bg-surface-container-low p-md text-on-surface-variant font-body-sm text-body-sm">
        No topic breakdown available yet.
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-sm">
      {safeData.map((subject) => {
        const open = openSubject === subject.subject;
        const isWeak = subject.score < 50;
        return (
          <div key={subject.subject} className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border overflow-hidden group">
            <div
              className={`p-md flex justify-between items-center cursor-pointer hover:bg-surface-bright transition-colors ${open ? 'border-b card-border' : ''}`}
              onClick={() => setOpenSubject(open ? null : subject.subject)}
            >
              <div className="flex flex-col w-3/4">
                <span className="font-label-md text-label-md text-on-surface mb-xs">{subject.subject}</span>
                <div className="w-full bg-tertiary-fixed rounded-full h-1.5">
                  <div
                    className={`${isWeak ? 'bg-error' : subject.score > 85 ? 'bg-primary' : 'bg-secondary-container'} h-1.5 rounded-full`}
                    style={{ width: `${subject.score}%` }}
                  />
                </div>
              </div>
              <div className="flex items-center gap-sm">
                <span className={`font-label-md text-label-md ${isWeak ? 'text-error' : subject.score > 85 ? 'text-primary' : 'text-secondary'}`}>
                  {subject.score}
                </span>
                <span
                  className={`material-symbols-outlined text-secondary transform transition-transform ${open ? 'rotate-180' : 'group-hover:rotate-180'}`}
                >
                  expand_more
                </span>
              </div>
            </div>

            {open && (
              <div className="bg-surface-container-low p-md flex flex-col gap-sm">
                {(subject.topics || []).map((topic) => (
                  <div key={topic.name} className="flex justify-between items-center">
                    <span className="font-body-sm text-body-sm text-secondary w-1/2 truncate">{topic.name}</span>
                    <div className="w-1/3 bg-tertiary-fixed rounded-full h-1">
                      <div
                        className={`${isWeak ? 'bg-error' : 'bg-secondary'} h-1 rounded-full`}
                        style={{ width: `${topic.score}%` }}
                      />
                    </div>
                    <span className="font-label-sm text-label-sm text-secondary w-8 text-right">{topic.score}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}
