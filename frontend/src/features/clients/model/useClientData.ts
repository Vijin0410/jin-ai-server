import { useCallback, useEffect, useState } from 'react';

export function useClientData<T>(request: (signal: AbortSignal) => Promise<T>) {
  const [data, setData] = useState<T>();
  const [error, setError] = useState('');
  const [attempt, setAttempt] = useState(0);
  const reload = useCallback(() => setAttempt((current) => current + 1), []);

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;
    setError('');
    setData(undefined);
    request(signal)
      .then((value) => {
        if (!signal.aborted) setData(value);
      })
      .catch((failure) => {
        if (!signal.aborted) setError(failure instanceof Error ? failure.message : '加载失败');
      });
    return () => controller.abort();
  }, [request, attempt]);

  return { data, error, reload, loading: data === undefined && !error };
}
