import { useCallback, useState } from 'react';
import { Plus, RefreshCw } from 'lucide-react';
import { useClientData } from '@/features/clients/model/useClientData';
import type { ClientRow } from '@/features/clients/model/clientTypes';
import { ClientAuditDrawer } from '@/features/clients/ui/ClientAuditDrawer';
import { ClientFormDialog } from '@/features/clients/ui/ClientFormDialog';
import { MappingDrawer } from '@/features/clients/ui/MappingDrawer';
import { clientApi } from '@/shared/api/modules/clientApi';
import { useDebounce } from '@/shared/hooks/useDebounce';
import { Badge } from '@/shared/ui/Badge';
import { Button } from '@/shared/ui/Button';
import { ConfirmDialog } from '@/shared/ui/ConfirmDialog';
import { EmptyState } from '@/shared/ui/EmptyState';
import { Input } from '@/shared/ui/Input';
import { Pagination } from '@/shared/ui/Pagination';
import { RequestError } from '@/shared/ui/RequestError';
import { Select } from '@/shared/ui/Select';
import { Table } from '@/shared/ui/Table';
import { useAuthStore } from '@/store/useAuthStore';

type Dialog =
  { kind: 'register' } | { kind: 'trust' | 'mapping' | 'audit' | 'status'; row: ClientRow };

export function ClientPage() {
  const can = useAuthStore((s) => s.hasPermission);
  const [keyword, setKeyword] = useState('');
  const [status, setStatus] = useState('');
  const [pageNum, setPage] = useState(1);
  const [dialog, setDialog] = useState<Dialog>();
  const [saving, setSaving] = useState(false);
  const [failure, setFailure] = useState('');
  const keywords = useDebounce(keyword.trim());
  const pageSize = 10;
  const { data, loading, error, reload } = useClientData(
    useCallback(
      (signal: AbortSignal) =>
        clientApi.list(
          { pageNum, pageSize, keywords, status: status === '' ? undefined : Number(status) },
          signal,
        ),
      [pageNum, keywords, status],
    ),
  );

  function close() {
    setDialog(undefined);
  }

  function saved() {
    close();
    setFailure('');
    if (dialog?.kind === 'register') {
      setKeyword('');
      setStatus('');
      setPage(1);
    } else if (dialog?.kind === 'status' && status && pageNum > 1 && data?.list.length === 1) {
      setPage(pageNum - 1);
      return;
    }
    reload();
  }

  async function toggle(row: ClientRow) {
    setSaving(true);
    try {
      await clientApi.toggle(row);
      saved();
    } catch (cause) {
      close();
      setFailure(cause instanceof Error ? cause.message : '更改状态失败');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-xl font-semibold">接入系统</h1>
        {can('ai:client:add') && (
          <Button icon={<Plus size={16} />} onClick={() => setDialog({ kind: 'register' })}>
            登记接入方
          </Button>
        )}
      </div>
      <div className="grid grid-cols-[1fr_auto] items-center gap-3 sm:flex">
        <div className="col-span-2 min-w-0 grow sm:max-w-sm">
          <Input
            clearable
            aria-label="搜索接入方"
            maxLength={64}
            placeholder="搜索接入方名称或标识"
            value={keyword}
            onChange={(event) => {
              setKeyword(event.target.value);
              setPage(1);
            }}
          />
        </div>
        <Select
          aria-label="接入方状态"
          className="sm:w-32"
          value={status}
          onChange={(event) => {
            setStatus(event.target.value);
            setPage(1);
          }}
        >
          <option value="">全部状态</option>
          <option value="1">已启用</option>
          <option value="0">已停用</option>
        </Select>
        <Button
          aria-label="刷新接入方"
          variant="secondary"
          className="size-10 px-0"
          disabled={loading}
          icon={<RefreshCw size={16} />}
          onClick={() => {
            setFailure('');
            reload();
          }}
        />
      </div>
      {failure && (
        <p role="alert" className="text-sm text-rose-600">
          {failure}
        </p>
      )}
      {error ? (
        <RequestError message={error} onRetry={reload} />
      ) : (
        <Table<ClientRow>
          className="max-sm:[&_table]:block max-sm:[&_thead]:sr-only max-sm:[&_tbody]:block max-sm:[&_tr]:grid max-sm:[&_tr]:grid-cols-[minmax(0,1fr)_auto] max-sm:[&_tr]:items-center max-sm:[&_tr]:gap-2 max-sm:[&_tr]:p-4"
          data={data?.list ?? []}
          loading={loading}
          rowKey={(row) => row.id}
          empty={<EmptyState title={keywords || status ? '暂无匹配记录' : '暂无接入方'} />}
          columns={[
            {
              title: '接入方',
              className: 'max-sm:p-0',
              render: (row) => (
                <div className="min-w-28 max-w-64 break-all">
                  <p className="font-medium">{row.name}</p>
                  <p className="mt-1 text-xs text-zinc-500">{row.clientId}</p>
                </div>
              ),
            },
            {
              title: '公钥版本',
              className: 'max-sm:col-span-2 max-sm:p-0',
              render: (row) => (
                <div className="flex flex-wrap items-center gap-2">
                  <span className="text-xs text-zinc-500 sm:hidden">公钥版本</span>
                  <span className="break-all">{row.keyVersion}</span>
                  {!row.trustAvailable && <Badge tone="warning">配置不可用</Badge>}
                </div>
              ),
            },
            {
              title: '接入状态',
              className: 'whitespace-nowrap max-sm:col-start-2 max-sm:row-start-1 max-sm:p-0',
              render: (row) => (
                <Badge tone={row.status === 1 ? 'success' : 'danger'}>
                  {row.status === 1 ? '已启用' : '已停用'}
                </Badge>
              ),
            },
            {
              title: '操作',
              className: 'max-sm:col-span-2 max-sm:px-0 max-sm:pt-1 max-sm:pb-0',
              align: 'right',
              render: (row) => (
                <div className="flex min-w-32 flex-wrap gap-1 sm:justify-end">
                  <Button
                    size="sm"
                    variant="soft"
                    onClick={() => setDialog({ kind: 'mapping', row })}
                  >
                    企业映射
                  </Button>
                  {can('ai:client:edit') && (
                    <Button
                      size="sm"
                      variant="ghost"
                      onClick={() => setDialog({ kind: 'trust', row })}
                    >
                      信任配置
                    </Button>
                  )}
                  {can('ai:client:audit') && (
                    <Button
                      size="sm"
                      variant="ghost"
                      onClick={() => setDialog({ kind: 'audit', row })}
                    >
                      变更记录
                    </Button>
                  )}
                  {can('ai:client:status') && (
                    <Button
                      size="sm"
                      variant={row.status === 1 ? 'danger' : 'secondary'}
                      disabled={row.status === 0 && !row.trustAvailable}
                      onClick={() => setDialog({ kind: 'status', row })}
                    >
                      {row.status === 1 ? '停用' : '启用'}
                    </Button>
                  )}
                </div>
              ),
            },
          ]}
        />
      )}
      {data && (
        <Pagination
          pageNum={pageNum}
          pageSize={pageSize}
          total={Number(data.total)}
          onChange={setPage}
        />
      )}
      {(dialog?.kind === 'register' || dialog?.kind === 'trust') && (
        <ClientFormDialog
          client={dialog.kind === 'register' ? null : dialog.row}
          onClose={close}
          onSaved={saved}
        />
      )}
      {dialog?.kind === 'mapping' && <MappingDrawer client={dialog.row} onClose={close} />}
      {dialog?.kind === 'audit' && <ClientAuditDrawer client={dialog.row} onClose={close} />}
      {dialog?.kind === 'status' && (
        <ConfirmDialog
          open
          title={dialog.row.status === 1 ? '停用接入方' : '启用接入方'}
          description={
            dialog.row.status === 1
              ? `停用后，${dialog.row.name} 的所有企业映射都将暂停生效。`
              : `启用后，${dialog.row.name} 已开启的有效映射将生效。`
          }
          danger={dialog.row.status === 1}
          confirmLabel={dialog.row.status === 1 ? '确认停用' : '确认启用'}
          loading={saving}
          onCancel={() => {
            if (!saving) close();
          }}
          onConfirm={() => toggle(dialog.row)}
        />
      )}
    </div>
  );
}
