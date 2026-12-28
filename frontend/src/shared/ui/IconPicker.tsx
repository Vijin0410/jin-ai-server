import { useEffect, useMemo, useRef, useState, type ComponentType } from 'react';
import {
  ChevronDown,
  Search,
  LayoutDashboard,
  Home,
  Settings,
  Users,
  User,
  ShieldCheck,
  Lock,
  BookOpen,
  FolderTree,
  File,
  List,
  LayoutGrid,
  Building2,
  Bell,
  Mail,
  Calendar,
  Database,
  Cloud,
  Image,
  Tag,
} from 'lucide-react';
import { Input } from '@/shared/ui/Input';
import { cn } from '@/shared/lib/cn';

type IconComp = ComponentType<{ className?: string }>;

// 显式导入通用图标，避免把整个图标库打进首屏。
const ICONS: Record<string, IconComp> = {
  LayoutDashboard,
  Home,
  Settings,
  Users,
  User,
  ShieldCheck,
  Lock,
  BookOpen,
  FolderTree,
  File,
  List,
  LayoutGrid,
  Building2,
  Bell,
  Mail,
  Calendar,
  Database,
  Cloud,
  Image,
  Tag,
};
const COMMON_ICONS = Object.keys(ICONS);

interface IconPickerProps {
  value?: string;
  onChange: (name: string) => void;
  placeholder?: string;
}

/**
 * 图标选择器：按钮触发下拉网格，按名搜索 lucide 图标并点选。
 * 图标库按需动态加载，避免首屏打包全量图标。
 */
export function IconPicker({ value, onChange, placeholder }: IconPickerProps) {
  const [open, setOpen] = useState(false);
  const [keyword, setKeyword] = useState('');
  const icons = ICONS;
  const ref = useRef<HTMLDivElement>(null);

  // 点击外部关闭下拉
  useEffect(() => {
    if (!open) {
      return;
    }
    function handleOutside(event: MouseEvent): void {
      if (ref.current && !ref.current.contains(event.target as Node)) {
        setOpen(false);
      }
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, [open]);

  const filtered = useMemo(() => {
    const kw = keyword.trim().toLowerCase();
    return COMMON_ICONS.filter((name) => !kw || name.toLowerCase().includes(kw));
  }, [keyword]);

  const CurrentIcon = value ? icons[value] : undefined;

  function handlePick(name: string): void {
    onChange(name);
    setOpen(false);
    setKeyword('');
  }

  return (
    <div ref={ref} className="relative">
      <button
        className="flex h-9 w-full items-center justify-between gap-2 rounded-md border border-app-line bg-white px-3 text-sm text-zinc-700 transition hover:border-app-accent/60 dark:border-zinc-700 dark:bg-zinc-900 dark:text-zinc-200"
        onClick={() => setOpen((current) => !current)}
        type="button"
      >
        <span className="flex items-center gap-2">
          {CurrentIcon ? <CurrentIcon className="size-4 text-app-accent" /> : null}
          <span className={cn(!value && 'text-zinc-400')}>
            {value || placeholder || '选择图标'}
          </span>
        </span>
        <ChevronDown className={cn('size-4 text-zinc-400 transition', open && 'rotate-180')} />
      </button>
      {open ? (
        <div className="absolute z-30 mt-1 w-full rounded-md border border-app-line bg-white shadow-lg dark:border-zinc-700 dark:bg-zinc-900">
          <div className="relative border-b border-app-line p-2 dark:border-zinc-800">
            <Search className="pointer-events-none absolute left-4 top-1/2 size-4 -translate-y-1/2 text-zinc-400" />
            <Input
              clearable
              className="w-full rounded-md border border-app-line bg-slate-50 py-1.5 pl-9 pr-3 text-sm outline-none dark:border-zinc-700 dark:bg-zinc-800"
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="搜索图标名"
              value={keyword}
            />
          </div>
          <div className="grid max-h-60 grid-cols-6 gap-1 overflow-y-auto p-2">
            {filtered.map((name) => {
              const Icon = icons[name];
              if (!Icon) {
                return null;
              }
              return (
                <button
                  className={cn(
                    'flex aspect-square items-center justify-center rounded text-zinc-600 transition hover:bg-app-accent/10 hover:text-app-accent dark:text-zinc-300',
                    name === value && 'bg-app-accent/10 text-app-accent',
                  )}
                  key={name}
                  onClick={() => handlePick(name)}
                  title={name}
                  type="button"
                >
                  <Icon className="size-5" />
                </button>
              );
            })}
          </div>
        </div>
      ) : null}
    </div>
  );
}
