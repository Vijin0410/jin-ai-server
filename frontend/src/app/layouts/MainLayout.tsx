/** 全局导航和租户切换。切换后重新创建租户内页面，避免显示旧租户的数据。 */
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { LayoutDashboard, LogOut, Moon, Sun } from 'lucide-react';
import { systemEntries } from '@/features/system/model/navigation';
import { TenantSwitcher } from '@/features/system/ui/TenantSwitcher';
import { cn } from '@/shared/lib/cn';
import { Brand } from '@/shared/ui/Brand';
import { Button } from '@/shared/ui/Button';
import { EmptyState } from '@/shared/ui/EmptyState';
import { useAppStore } from '@/store/useAppStore';
import { useAuthStore } from '@/store/useAuthStore';
import { useTenantStore } from '@/store/useTenantStore';

const navigation = [
  { title: '平台首页', path: '/', permission: '', icon: LayoutDashboard, platform: true },
  ...systemEntries,
];

export function MainLayout() {
  const location = useLocation();
  const allowed = useAuthStore((s) => s.hasPermission);
  const root = useAuthStore((s) => s.hasRole('ROOT'));
  const user = useAuthStore((s) => s.user);
  const clear = useAuthStore((s) => s.clearSession);
  const toggle = useAppStore((s) => s.toggleTheme);
  const theme = useAppStore((s) => s.theme);
  const tenantId = useTenantStore((s) => s.tenantId);
  const current = navigation.find((entry) => entry.path === location.pathname);
  return (
    <div className="min-h-dvh bg-app-paper text-app-ink dark:bg-zinc-950 dark:text-zinc-100">
      <header className="flex flex-wrap items-center justify-between gap-x-4 gap-y-3 border-b border-app-line bg-white px-4 py-3 md:px-6 dark:border-zinc-800 dark:bg-zinc-900">
        <NavLink to="/" className="inline-flex items-center gap-5">
          <Brand />
          <span className="hidden border-l border-app-line pl-5 text-sm text-zinc-500 lg:block dark:border-zinc-700 dark:text-zinc-300">
            企业级 AI 应用平台
          </span>
        </NavLink>
        {root && (
          <div className="order-last w-full sm:order-none sm:ml-auto sm:w-auto">
            <TenantSwitcher />
          </div>
        )}
        <div className="flex items-center gap-1 sm:gap-2">
          <Button
            variant="ghost"
            className="size-9 px-0"
            aria-label="切换主题"
            onClick={toggle}
            icon={theme === 'dark' ? <Sun size={17} /> : <Moon size={17} />}
          />
          <span className="hidden max-w-40 truncate border-l border-app-line pl-4 text-sm sm:inline dark:border-zinc-700">
            {user?.nickname || user?.username}
          </span>
          <Button variant="ghost" onClick={clear} className="px-2" icon={<LogOut size={16} />}>
            退出
          </Button>
        </div>
      </header>
      <div className="mx-auto flex min-h-[calc(100dvh-65px)] flex-col lg:flex-row">
        <nav
          aria-label="主导航"
          className="flex gap-1 overflow-x-auto border-b border-app-line bg-white p-2.5 lg:w-52 lg:shrink-0 lg:flex-col lg:border-r lg:border-b-0 lg:p-4 lg:pt-7 dark:border-zinc-800 dark:bg-zinc-900"
        >
          {navigation
            .filter(({ permission }) => !permission || allowed(permission))
            .map(({ title, path, icon: Icon }) => (
              <NavLink
                key={path}
                end
                to={path}
                className={({ isActive }) =>
                  cn(
                    'inline-flex shrink-0 items-center gap-2.5 rounded-lg px-3 py-2.5 text-sm transition lg:px-4',
                    isActive
                      ? 'bg-app-lilac font-semibold text-app-accent dark:bg-violet-400/15 dark:text-violet-300'
                      : 'text-zinc-600 hover:bg-app-paper hover:text-app-ink dark:text-zinc-300 dark:hover:bg-zinc-800 dark:hover:text-white',
                  )
                }
              >
                <Icon size={17} aria-hidden="true" />
                {title}
              </NavLink>
            ))}
        </nav>
        <main className="mx-auto w-full min-w-0 max-w-[1440px] flex-1 p-4 sm:p-7 xl:p-10">
          {root && !tenantId && current?.platform === false ? (
            <EmptyState
              title="请选择管理组织"
              description="在顶部选择组织后，即可管理该组织的数据。"
            />
          ) : (
            <Outlet key={tenantId} />
          )}
        </main>
      </div>
    </div>
  );
}
