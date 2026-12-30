import { get, post, put } from '@/shared/api/client';
import type { ClientForm, MappingForm } from '@/features/clients/model/clientSchemas';
import type {
  AuditRow,
  ClientRow,
  MappingRow,
  StatusRecord,
  TargetOption,
  TrustOption,
} from '@/features/clients/model/clientTypes';
import type { PageData, PageParams } from '@/types';

const base = '/api/v1/ai/clients';

function changeStatus(path: string, row: StatusRecord) {
  return put<void>(path, { revision: row.revision, status: row.status === 1 ? 0 : 1 });
}

export const clientApi = {
  list(params: PageParams & { keywords: string; status?: number }, signal: AbortSignal) {
    return get<PageData<ClientRow>>(base + '/page', { params, signal });
  },
  trusts(signal: AbortSignal) {
    return get<TrustOption[]>(base + '/trust/options', { signal });
  },
  register(form: ClientForm) {
    return post<void>(base + '/add', form);
  },
  changeTrust(row: ClientRow, { trustRef, keyVersion }: ClientForm) {
    return put<void>(`${base}/${row.id}/trust`, { trustRef, keyVersion, revision: row.revision });
  },
  toggle(row: ClientRow) {
    return changeStatus(`${base}/${row.id}/status`, row);
  },
  targets(signal: AbortSignal) {
    return get<TargetOption[]>(base + '/targets/options', { signal });
  },
  mappings(id: string, params: PageParams, signal: AbortSignal) {
    return get<PageData<MappingRow>>(`${base}/${id}/mappings/page`, { params, signal });
  },
  addMapping(id: string, form: MappingForm) {
    return post<void>(`${base}/${id}/mappings/add`, form);
  },
  toggleMapping(row: MappingRow) {
    return changeStatus(`${base}/mappings/${row.id}/status`, row);
  },
  check(id: string, externalTenantId: string) {
    return get<MappingForm & { clientId: string; keyVersion: string }>(
      `${base}/${id}/mappings/check`,
      { params: { externalTenantId } },
    );
  },
  audits(id: string, params: PageParams, signal: AbortSignal) {
    return get<PageData<AuditRow>>(`${base}/${id}/audits/page`, { params, signal });
  },
};
