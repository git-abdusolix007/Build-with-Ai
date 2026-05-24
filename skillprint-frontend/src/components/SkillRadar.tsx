import {
  PolarAngleAxis,
  PolarGrid,
  Radar,
  RadarChart,
  ResponsiveContainer,
} from 'recharts';
import { SkillProfile } from '../types';

interface SkillRadarProps {
  data?: SkillProfile[] | null;
}

export default function SkillRadar({ data }: SkillRadarProps) {
  const safeData = (data || []).filter((item) => typeof item?.score === 'number' && Number.isFinite(item.score));

  return (
    <div className="bg-surface-container-lowest rounded-xl shadow-level-1 card-border p-xl flex flex-col items-center justify-center relative overflow-hidden group">
      <div className="absolute top-md right-md bg-primary-container text-on-primary-container font-label-sm text-label-sm px-sm py-xs rounded opacity-90">
        Analysis View
      </div>
      <div className="relative w-full h-[320px] my-lg">
        {safeData.length ? (
          <ResponsiveContainer width="100%" height="100%">
            <RadarChart data={safeData} outerRadius="68%">
              <PolarGrid stroke="#e0e3e5" />
              <PolarAngleAxis dataKey="axis" tick={{ fill: '#505f76', fontSize: 11, fontWeight: 700 }} />
              <Radar
                dataKey="score"
                fill="#0f6e56"
                fillOpacity={0.15}
                stroke="#0f6e56"
                strokeWidth={1.5}
                animationDuration={800}
              />
            </RadarChart>
          </ResponsiveContainer>
        ) : (
          <div className="h-full w-full grid place-items-center text-on-surface-variant font-body-sm text-body-sm">
            No radar data yet.
          </div>
        )}
      </div>
    </div>
  );
}
