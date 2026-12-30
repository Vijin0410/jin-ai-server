import type { ClientForm, MappingForm } from './clientSchemas';

export type TrustOption = Pick<ClientForm, 'clientId' | 'trustRef' | 'keyVersion'>;

export interface StatusRecord {
  id: string;
  status: 0 | 1;
  revision: number;
}

export interface ClientRow extends StatusRecord {
  clientId: string;
  name: string;
  keyVersion: string;
  trustAvailable: boolean;
}

export interface MappingRow extends StatusRecord, MappingForm {
  targetTenantName: string | null;
}

export interface TargetOption {
  targetTenantId: string;
  targetTenantName: string;
}

export interface AuditRow {
  id: string;
  action: string;
  externalTenantId: string | null;
  targetTenantId: string | null;
  previousVersion: string | null;
  keyVersion: string;
  operatorId: string;
  operatorName: string;
  createTime: string;
}
