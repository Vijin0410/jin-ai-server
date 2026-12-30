import { useCallback, useState } from 'react';
import { Plus } from 'lucide-react';
import { clientApi } from '@/shared/api/modules/clientApi';
import { Badge } from '@/shared/ui/Badge';
import { Button } from '@/shared/ui/Button';
import { Card } from '@/shared/ui/Card';
import { ConfirmDialog } from '@/shared/ui/ConfirmDialog';
import { Drawer } from '@/shared/ui/Drawer';
import { EmptyState } from '@/shared/ui/EmptyState';
import { PageLoading } from '@/shared/ui/PageLoading';
import { Pagination } from '@/shared/ui/Pagination';
import { RequestError } from '@/shared/ui/RequestError';
import { useAuthStore } from '@/store/useAuthStore';
import type { ClientRow, MappingRow } from '../model/clientTypes';
import { useClientData } from '../model/useClientData';
import { MappingFormDialog } from './MappingFormDialog';

export function MappingDrawer({ client, onClose }: { client: ClientRow; onClose: () => void }) {
  const canMap = useAuthStore((s) => s.hasPermission('ai:client:map'));
  const [pageNum, setPage] = useState(1);
  const [creating, setCreating] = useState(false);
  const [pending, setPending] = useState<MappingRow | null>(null);
  const [saving, setSaving] = useState(false);
  const [checking, setChecking] = useState('');
  const [feedback, setFeedback] = useState<{ id: string; message: string; ok: boolean }>();
  const pageSize = 10;
  const { data, loading, error, reload } = useClientData(
    useCallback(
      (signal: AbortSignal) => clientApi.mappings(client.id, { pageNum, pageSize }, signal),
      [client.id, pageNum],
    ),
  );

  async function toggle() {
    if (!pending) return;
    setSaving(true);
    setFeedback(undefined);
    try {
      await clientApi.toggleMapping(pending);
      reload();
    } catch (failure) {
      setFeedback({
        id: pending.id,
        ok: false,
        message: failure instanceof Error ? failure.message : '更改状态失败',
      });
    } finally {
      setPending(null);
      setSaving(false);
    }
  }

  async function check(row: MappingRow) {
    setFeedback(undefined);
    setChecking(row.id);
    try {
      const result = await clientApi.check(client.id, row.externalTenantId);
      const matches = result.targetTenantId === row.targetTenantId;
      setFeedback({
        id: row.id,
        ok: matches,
        message: matches
          ? '映射有效 · 公钥版本 ' + result.keyVersion
          : '目标企业已变更，请刷新后核对',
      });
    } catch (failure) {
      setFeedback({
        id: row.id,
        ok: false,
        message: failure instanceof Error ? failure.message : '校验失败',
      });
    } finally {
      setChecking('');
    }
  }

  return (
    <Drawer
      open
      title="企业映射"
      width="560px"
      description={client.name + ' · ' + client.clientId}
      onClose={onClose}
    >
      <div className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <p className="text-sm text-zinc-500 dark:text-zinc-400">
            {client.status === 0
              ? '接入方已停用，所有映射暂停生效。'
              : !client.trustAvailable
                ? '信任配置不可用，映射校验将被拒绝。'
                : '按外部企业号核对当前可用的目标企业。'}
          </p>
          {canMap && (
            <Button
              size="sm"
              disabled={!!checking}
              onClick={() => setCreating(true)}
              icon={<Plus size={15} />}
            >
              新增映射
            </Button>
          )}
        </div>
        {loading ? (
          <PageLoading />
        ) : error ? (
          <RequestError message={error} onRetry={reload} />
        ) : !data?.list.length ? (
          <EmptyState title="暂无映射" />
        ) : (
          <>
            {data.list.map((row) => (
              <Card
                key={row.id}
                title={<span className="break-all">外部企业 {row.externalTenantId}</span>}
                extra={
                  <Badge tone={row.status === 1 ? 'success' : 'neutral'}>
                    {row.status === 1 ? '映射启用' : '映射停用'}
                  </Badge>
                }
              >
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div className="min-w-0 break-all">
                    <p className="text-sm font-medium">{row.targetTenantName || '暂无'}</p>
                    <p className="mt-1 text-xs text-zinc-500">企业 ID · {row.targetTenantId}</p>
                  </div>
                  <div className="flex gap-2">
                    {row.status === 1 && (
                      <Button
                        size="sm"
                        variant="secondary"
                        disabled={!!checking}
                        loading={checking === row.id}
                        onClick={() => void check(row)}
                      >
                        校验
                      </Button>
                    )}
                    {canMap && (
                      <Button
                        size="sm"
                        variant={row.status === 1 ? 'danger' : 'soft'}
                        disabled={!!checking}
                        onClick={() => setPending(row)}
                      >
                        {row.status === 1 ? '停用' : '启用'}
                      </Button>
                    )}
                  </div>
                </div>
                {feedback?.id === row.id && (
                  <p
                    role={feedback.ok ? 'status' : 'alert'}
                    className={
                      feedback.ok ? 'mt-3 text-sm text-emerald-600' : 'mt-3 text-sm text-rose-600'
                    }
                  >
                    {feedback.message}
                  </p>
                )}
              </Card>
            ))}
            <Pagination
              pageNum={pageNum}
              pageSize={pageSize}
              total={Number(data.total)}
              onChange={(page) => {
                setFeedback(undefined);
                setPage(page);
              }}
            />
          </>
        )}
      </div>
      {creating && (
        <MappingFormDialog
          client={client}
          onClose={() => setCreating(false)}
          onSaved={() => {
            setCreating(false);
            setFeedback(undefined);
            if (pageNum === 1) reload();
            else setPage(1);
          }}
        />
      )}
      {pending && (
        <ConfirmDialog
          open
          title={pending.status === 1 ? '停用映射' : '启用映射'}
          description={`外部企业 ${pending.externalTenantId} 将${pending.status === 1 ? '停止' : '开始'}映射到 ${pending.targetTenantName ?? pending.targetTenantId}。`}
          confirmLabel={pending.status === 1 ? '确认停用' : '确认启用'}
          onCancel={() => {
            if (!saving) setPending(null);
          }}
          onConfirm={toggle}
          loading={saving}
          danger={pending.status === 1}
        />
      )}
    </Drawer>
  );
}
