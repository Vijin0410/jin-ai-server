/** 首页按登录权限列出入口，区分平台管理与组织内操作，数据来自当前会话。 */
import { ArrowUpRight, Building2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { systemEntries } from '@/features/system/model/navigation';
import { EmptyState } from '@/shared/ui/EmptyState';
import { useAuthStore } from '@/store/useAuthStore';
import { useTenantStore } from '@/store/useTenantStore';

export function HomePage() {
  const user = useAuthStore((s) => s.user);
  const root = useAuthStore((s) => s.hasRole('ROOT'));
  const allowed = useAuthStore((s) => s.hasPermission);
  const tenantId = useTenantStore((s) => s.tenantId);
  const targetId = root ? tenantId : user?.tenantId;
  const visible = systemEntries.filter((entry) => allowed(entry.permission));
  const name = user?.nickname || user?.username || '暂无';
  return (
    <div className="mx-auto max-w-[1120px] space-y-8">
      <section className="rounded-2xl bg-linear-to-br from-[#25215c] to-[#5142bd] p-6 text-white shadow-sm sm:p-8">
        <h1 className="text-xl font-semibold tracking-tight sm:text-2xl">
          Jin AI · 企业级 AI 应用平台
        </h1>
        <p className="mt-2 text-sm leading-6 text-indigo-100">
          管理企业成员与角色，按组织划分平台访问权限。
        </p>
        <div className="mt-6 flex flex-wrap items-center gap-4 border-t border-white/15 pt-5">
          <span
            aria-hidden="true"
            className="grid size-12 shrink-0 place-items-center rounded-full bg-white/15 text-xl font-semibold ring-1 ring-white/20"
          >
            {name.slice(0, 1)}
          </span>
          <div className="min-w-0 flex-1">
            <p className="truncate text-lg font-semibold">{name}</p>
            <p className="mt-1 truncate text-sm text-indigo-100">
              {user?.username} · {root ? '平台管理员' : user?.roles.join(' / ') || '暂无角色'}
            </p>
          </div>
          <div className="flex w-full items-center gap-3 rounded-xl border border-white/15 bg-white/10 px-4 py-3 sm:w-auto">
            <Building2 aria-hidden="true" className="size-5 shrink-0 text-indigo-200" />
            <div>
              <p className="text-xs text-indigo-200">{root ? '当前管理范围' : '所属组织'}</p>
              <p className="mt-1 text-sm font-semibold break-all">
                {targetId ? `组织 ID · ${targetId}` : root ? '平台' : '暂无'}
              </p>
            </div>
          </div>
        </div>
      </section>
      {visible.length === 0 && (
        <EmptyState
          title="暂无可访问的管理入口"
          description="如需使用管理功能，请联系管理员分配权限。"
        />
      )}
      {[true, false].map((platform) => {
        const entries = visible.filter((entry) => entry.platform === platform);
        if (!entries.length) return null;
        return (
          <section key={String(platform)}>
            <div className="mb-4 flex flex-wrap items-baseline gap-x-4 gap-y-1">
              <h2 className="text-lg font-semibold">{platform ? '平台管理' : '组织管理'}</h2>
              {root && !platform && !tenantId && (
                <p className="text-sm text-zinc-500 dark:text-zinc-400">
                  请先在顶部选择要管理的组织。
                </p>
              )}
            </div>
            <div className="grid gap-4 md:grid-cols-2">
              {entries.map(({ path, title, description, icon: Icon }) => (
                <Link
                  key={path}
                  to={path}
                  className="group flex items-center gap-4 rounded-xl border border-app-line bg-white p-5 transition hover:border-app-accent/50 hover:shadow-sm focus-visible:outline-app-accent dark:border-zinc-800 dark:bg-zinc-900 dark:hover:border-violet-400"
                >
                  <span className="grid size-11 shrink-0 place-items-center rounded-xl bg-app-lilac text-app-accent dark:bg-violet-400/15 dark:text-violet-300">
                    <Icon size={21} aria-hidden="true" />
                  </span>
                  <div>
                    <h3 className="font-semibold">{title}</h3>
                    <p className="mt-1.5 text-sm leading-6 text-zinc-500 dark:text-zinc-400">
                      {description}
                    </p>
                  </div>
                  <ArrowUpRight
                    aria-hidden="true"
                    className="ml-auto size-4 shrink-0 text-zinc-400 group-hover:text-app-accent dark:group-hover:text-violet-300"
                  />
                </Link>
              ))}
            </div>
          </section>
        );
      })}
    </div>
  );
}
