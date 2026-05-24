interface TopBarProps {
  title: string;
  hasSidebar?: boolean;
}

export default function TopBar({ title, hasSidebar = true }: TopBarProps) {
  return (
    <header
      className={`bg-surface fixed top-0 ${hasSidebar ? 'right-0 w-[calc(100%-260px)]' : 'left-0 w-full'} h-16 shadow-sm z-10`}
    >
      <div className="flex justify-between items-center px-xl w-full h-full transition-all duration-300 ease-in-out">
        <div className="font-headline-md text-headline-md font-extrabold text-primary">{title}</div>
        <div className="flex items-center gap-md">
          <div className="relative hidden lg:block">
            <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant text-[20px]">
              search
            </span>
            <input
              className="pl-10 pr-4 py-2 bg-surface-container-low border-none rounded-full font-body-sm text-body-sm focus:ring-2 focus:ring-primary outline-none w-64 text-on-surface"
              placeholder="Search..."
              type="text"
            />
          </div>
          <button className="text-on-surface-variant hover:bg-surface-container-low rounded-full p-2 flex items-center justify-center">
            <span className="material-symbols-outlined">notifications</span>
          </button>
          <button className="text-on-surface-variant hover:bg-surface-container-low rounded-full p-2 flex items-center justify-center">
            <span className="material-symbols-outlined">help</span>
          </button>
          <button className="text-on-surface-variant hover:bg-surface-container-low rounded-full p-2 flex items-center justify-center ml-sm">
            <div className="w-8 h-8 rounded-full border border-outline-variant bg-surface-container-high" />
          </button>
        </div>
      </div>
    </header>
  );
}
