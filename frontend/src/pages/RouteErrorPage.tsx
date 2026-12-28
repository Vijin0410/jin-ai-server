import { isRouteErrorResponse, useRouteError } from 'react-router-dom';
import { Button } from '@/shared/ui/Button';

export function RouteErrorPage() {
  const error = useRouteError();
  const message = isRouteErrorResponse(error)
    ? `页面加载失败（${error.status}）`
    : '页面暂时无法加载，请重试。';
  return (
    <main className="mx-auto max-w-lg space-y-4 p-8">
      <h1 className="text-xl font-semibold">页面加载失败</h1>
      <p role="alert" className="text-sm text-zinc-500">
        {message}
      </p>
      <Button onClick={() => window.location.reload()}>重新加载</Button>
    </main>
  );
}
