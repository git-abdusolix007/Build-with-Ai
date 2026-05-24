import { Link } from 'react-router-dom';

interface SidebarProps {
  active: 'professor' | 'student' | 'career' | 'report';
}

const navItems = [
  { key: 'professor', label: 'Dashboard', icon: 'dashboard', to: '/professor' },
  { key: 'report', label: 'Reports', icon: 'description', to: '/report/1' },
  { key: 'student', label: 'Students', icon: 'group', to: '/student/1' },
  { key: 'career', label: 'Find Matches', icon: 'settings', to: '/career' },
] as const;

export default function Sidebar({ active }: SidebarProps) {
  return (
    <nav className="bg-surface-container-lowest fixed left-0 top-0 h-full w-sidebar_width border-r border-outline-variant z-20">
      <div className="flex flex-col h-full py-xl px-md">
        <div className="mb-xl px-sm">
          <span className="font-headline-md text-headline-md font-bold text-primary">SkillPrint</span>
          <p className="font-body-sm text-body-sm text-on-surface-variant mt-1">University Portal</p>
        </div>

        <div className="space-y-sm flex-1">
          {navItems.map((item) => {
            const isActive = item.key === active;
            return (
              <Link
                key={item.key}
                className={
                  isActive
                    ? 'flex items-center gap-md px-md py-sm bg-primary text-on-primary rounded-xl border-l-2 border-primary font-label-md text-label-md'
                    : 'flex items-center gap-md px-md py-sm text-secondary hover:text-primary hover:bg-surface-container-high transition-colors duration-200 cursor-pointer active:scale-95 transition-transform rounded-xl font-label-md text-label-md'
                }
                to={item.to}
              >
                <span
                  className="material-symbols-outlined"
                  style={isActive ? { fontVariationSettings: "'FILL' 1" } : undefined}
                >
                  {item.icon}
                </span>
                {item.label}
              </Link>
            );
          })}
        </div>

        <div className="pt-lg border-t border-outline-variant mt-auto">
          <button className="w-full py-2 px-4 bg-surface-container-high hover:bg-surface-variant text-primary font-label-md text-label-md rounded-xl transition-colors border border-outline-variant flex items-center justify-center gap-2">
            <span className="material-symbols-outlined text-[18px]">add</span>
            Create New Exam
          </button>
        </div>
      </div>
    </nav>
  );
}
