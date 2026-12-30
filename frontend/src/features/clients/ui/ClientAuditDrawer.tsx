import { useCallback, useState } from 'react';
import { clientApi } from '@/shared/api/modules/clientApi';
import { Card } from '@/shared/ui/Card';
import { Drawer } from '@/shared/ui/Drawer';
import { EmptyState } from '@/shared/ui/EmptyState';
import { PageLoading } from '@/shared/ui/PageLoading';
import { Pagination } from '@/shared/ui/Pagination';
import { RequestError } from '@/shared/ui/RequestError';
import type { ClientRow } from '../model/clientTypes';
import { useClientData } from '../model/useClientData';

const actions: Record<string, string> = {
  REGISTER: '登记接入方',
  CHANGE_TRUST: '变更信任配置',
  ENABLE: '启用接入方',
  DISABLE: '停用接入方',
  ADD_MAPPING: '新增映射',
  ENABLE_MAPPING: '启用映射',
  DISABLE_MAPPING: '停用映射',
};

export function ClientAuditDrawer({ client, onClose }: { client: ClientRow; onClose: () => void }) {
  const [pageNum, setPage] = useState(1);
  const pageSize = 10;
  const { data, error, loading, reload } = useClientData(
    useCallback(
      (signal: AbortSignal) => clientApi.audits(client.id, { pageNum, pageSize }, signal),
      [client.id, pageNum],
    ),
  );

  return (
    <Drawer
      open
      title="变更记录"
      description={client.name + ' · ' + client.clientId}
      onClose={onClose}
    >
      {loading ? (
        <PageLoading />
      ) : error ? (
        <RequestError message={error} onRetry={reload} />
      ) : !data?.list.length ? (
        <EmptyState title="暂无记录" />
      ) : (
        <div className="space-y-3">
          {data.list.map((item) => (
            <Card
              key={item.id}
              title={actions[item.action] ?? item.action}
              extra={<time className="text-xs text-zinc-500">{item.createTime}</time>}
            >
              <div className="space-y-1 break-all text-sm">
                {item.externalTenantId && (
                  <p>
                    外部企业 {item.externalTenantId} → 平台企业 {item.targetTenantId}
                  </p>
                )}
                <p>
                  公钥版本 {item.previousVersion && item.previousVersion + ' → '}
                  {item.keyVersion}
                </p>
                <p className="text-xs text-zinc-500">
                  操作人 {item.operatorName} · {item.operatorId}
                </p>
              </div>
            </Card>
          ))}
          <Pagination
            total={Number(data.total)}
            pageNum={pageNum}
            pageSize={pageSize}
            onChange={setPage}
          />
        </div>
      )}
    </Drawer>
  );
}
