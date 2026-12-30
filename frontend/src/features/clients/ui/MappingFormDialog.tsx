import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { clientApi } from '@/shared/api/modules/clientApi';
import { Button } from '@/shared/ui/Button';
import { Field } from '@/shared/ui/Field';
import { Input } from '@/shared/ui/Input';
import { Modal } from '@/shared/ui/Modal';
import { PageLoading } from '@/shared/ui/PageLoading';
import { RequestError } from '@/shared/ui/RequestError';
import { Select } from '@/shared/ui/Select';
import { mappingSchema, type MappingForm } from '../model/clientSchemas';
import type { ClientRow } from '../model/clientTypes';
import { useClientData } from '../model/useClientData';

interface MappingFormDialogProps {
  client: ClientRow;
  onClose: () => void;
  onSaved: () => void;
}

export function MappingFormDialog({ client, onClose, onSaved }: MappingFormDialogProps) {
  const { data, error, loading, reload } = useClientData(clientApi.targets);
  const {
    register,
    setError,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<MappingForm>({
    resolver: zodResolver(mappingSchema),
    defaultValues: { externalTenantId: '', targetTenantId: '' },
  });

  const submit = handleSubmit(async (values) => {
    try {
      await clientApi.addMapping(client.id, values);
      onSaved();
    } catch (failure) {
      setError('root', { message: failure instanceof Error ? failure.message : '保存失败' });
    }
  });

  return (
    <Modal
      open
      title="新增企业映射"
      maxWidthClassName="max-w-lg"
      description={client.name + ' · 同一外部企业号只能启用一条映射。'}
      onClose={() => {
        if (!isSubmitting) onClose();
      }}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={isSubmitting}>
            取消
          </Button>
          <Button
            type="submit"
            form="client-mapping"
            loading={isSubmitting}
            disabled={!data?.length}
          >
            确认映射
          </Button>
        </>
      }
    >
      {loading ? (
        <PageLoading />
      ) : error ? (
        <RequestError message={error} onRetry={reload} />
      ) : !data?.length ? (
        <p role="status" className="text-sm">
          暂无可用企业，请先开通或启用目标企业。
        </p>
      ) : (
        <form id="client-mapping" className="space-y-4" onSubmit={submit}>
          <Field label="外部企业号" required error={errors.externalTenantId?.message}>
            <Input
              {...register('externalTenantId')}
              invalid={!!errors.externalTenantId}
              maxLength={64}
            />
          </Field>
          <Field label="目标企业" required error={errors.targetTenantId?.message}>
            <Select {...register('targetTenantId')} invalid={!!errors.targetTenantId}>
              <option value="">请选择平台企业</option>
              {data.map(({ targetTenantId, targetTenantName }) => (
                <option key={targetTenantId} value={targetTenantId}>
                  {targetTenantName} · {targetTenantId}
                </option>
              ))}
            </Select>
          </Field>
          {errors.root && (
            <p role="alert" className="text-sm text-rose-600">
              {errors.root.message}
            </p>
          )}
        </form>
      )}
    </Modal>
  );
}
