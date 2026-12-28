/** 桌面端以一组相交曲线呈现平台品牌，窄屏将空间优先留给登录表单。 */
import { LoginForm } from '@/features/auth/ui/LoginForm';
import { Brand } from '@/shared/ui/Brand';

export function LoginPage() {
  return (
    <main className="grid min-h-dvh bg-white text-app-ink lg:grid-cols-[1fr_1.04fr] dark:bg-zinc-950 dark:text-zinc-100">
      <aside className="relative isolate hidden overflow-hidden bg-linear-to-br from-[#15163e] via-[#29216f] to-[#6251d6] px-[5vw] py-[7vh] text-white lg:flex lg:flex-col">
        <Brand inverted />
        <div className="my-auto max-w-xl pt-6 pb-[32vh]">
          <p className="mb-5 flex items-center gap-3 text-xs font-semibold tracking-[.18em] text-indigo-200">
            <span className="h-px w-8 bg-indigo-300" /> JIN AI PLATFORM
          </p>
          <p className="text-[clamp(2rem,3.5vw,4rem)] leading-[1.35] font-semibold tracking-tight">
            企业级 AI 应用平台
          </p>
          <p className="mt-6 text-base leading-7 text-indigo-100">
            为企业团队统一管理成员、角色与访问权限。
          </p>
        </div>
        <svg
          aria-hidden="true"
          viewBox="0 0 640 360"
          preserveAspectRatio="none"
          className="absolute inset-x-0 bottom-0 -z-10 h-[42vh] w-full"
        >
          <defs>
            <linearGradient id="strands">
              <stop stopColor="#9080ff" />
              <stop offset=".5" stopColor="#c7f6ff" />
              <stop offset="1" stopColor="#f4b4fc" />
            </linearGradient>
          </defs>
          <g fill="none" stroke="url(#strands)" strokeWidth="1" opacity=".58">
            {Array.from({ length: 42 }, (_, i) => (
              <path
                key={i}
                d={`M-15 ${95 + i * 4} C175 ${-125 + i * 12},386 ${595 - i * 12},660 ${75 + i * 5}`}
              />
            ))}
          </g>
          <g fill="white" stroke="#ccc4ff" strokeWidth="7" strokeOpacity=".25">
            <circle cx="107" cy="115" r="3.5" />
            <circle cx="307" cy="190" r="4" />
            <circle cx="531" cy="129" r="3" />
          </g>
        </svg>
      </aside>
      <section className="flex flex-col items-center justify-center gap-10 px-6 py-12 md:px-12">
        <div className="w-full max-w-[380px] lg:hidden">
          <Brand />
          <p className="mt-3 text-sm text-zinc-500 dark:text-zinc-400">企业级 AI 应用平台</p>
        </div>
        <LoginForm />
      </section>
    </main>
  );
}
