/** 登录页与应用导航共用的品牌标识。 */
import { cn } from '@/shared/lib/cn';

interface BrandProps {
  inverted?: boolean;
}

export function Brand({ inverted = false }: BrandProps) {
  return (
    <span className="inline-flex items-center gap-2.5">
      <svg
        viewBox="0 0 36 36"
        className={cn(
          'size-9 rounded-[11px]',
          inverted ? 'bg-white text-app-accent' : 'bg-app-accent text-white',
        )}
        aria-hidden="true"
      >
        <path
          d="M7 21Q7 28 14 28T21 21V12H13"
          fill="none"
          stroke="currentColor"
          strokeWidth="4"
          strokeLinecap="round"
        />
        <path d="M28 3Q28 9 22 9Q28 9 28 15Q28 9 34 9Q28 9 28 3" fill="currentColor" />
      </svg>
      <span className="text-2xl font-bold tracking-tight">Jin AI</span>
    </span>
  );
}
