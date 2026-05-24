import { Question } from '../types';
import TagBadge from './TagBadge';

interface QuestionCardProps {
  question: Question;
}

function bloomVariant(level: string) {
  if (level === 'Apply' || level === 'Analyze' || level === 'Analyse') return 'bloom-apply';
  if (level === 'Evaluate') return 'bloom-evaluate';
  if (level === 'Create') return 'bloom-create';
  return 'bloom-default';
}

export default function QuestionCard({ question }: QuestionCardProps) {
  return (
    <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-md shadow-level-1 hover:shadow-level-2 transition-shadow duration-200 cursor-pointer group">
      <div className="flex items-start gap-md mb-md">
        <span className="font-label-md text-label-md text-primary bg-primary-container/20 px-2 py-1 rounded-md">
          Q{question.order || 0}
        </span>
        <p className="font-body-md text-body-md text-on-surface line-clamp-2">{question.text || 'Untitled question'}</p>
      </div>
      <div className="flex flex-wrap gap-2">
        <TagBadge label={question.subject || 'General'} variant="subject" />
        <TagBadge label={question.topic || 'General Topic'} variant="topic" />
        <TagBadge label={question.bloomLevel || 'Understand'} variant={bloomVariant(question.bloomLevel || 'Understand')} />
      </div>
    </div>
  );
}
