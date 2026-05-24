interface TagBadgeProps {
  label: string;
  variant?: 'subject' | 'topic' | 'bloom-default' | 'bloom-apply' | 'bloom-evaluate' | 'bloom-create';
}

const variantClassMap: Record<NonNullable<TagBadgeProps['variant']>, string> = {
  subject:
    'font-label-sm text-label-sm bg-surface-container-highest text-on-surface-variant px-2 py-1 rounded-full uppercase tracking-wider',
  topic:
    'font-label-sm text-label-sm bg-secondary-container text-on-secondary-container px-2 py-1 rounded-full uppercase tracking-wider',
  'bloom-default':
    'font-label-sm text-label-sm bg-secondary-container text-on-secondary-container px-2 py-1 rounded-full uppercase tracking-wider',
  'bloom-apply':
    'font-label-sm text-label-sm bg-bloom-apply-bg text-bloom-apply-text px-2 py-1 rounded-full uppercase tracking-wider border border-bloom-apply-border',
  'bloom-evaluate':
    'font-label-sm text-label-sm bg-bloom-evaluate-bg text-bloom-evaluate-text px-2 py-1 rounded-full uppercase tracking-wider border border-bloom-evaluate-border',
  'bloom-create':
    'font-label-sm text-label-sm bg-bloom-create-bg text-bloom-create-text px-2 py-1 rounded-full uppercase tracking-wider border border-bloom-create-border',
};

export default function TagBadge({ label, variant = 'subject' }: TagBadgeProps) {
  return <span className={variantClassMap[variant]}>{label}</span>;
}
