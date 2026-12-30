import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { clientApi } from '@/shared/api/modules/clientApi';
import { Button } from '@/shared/ui/Button';
import { Field } from '@/shared/ui/Field';
import { Input } from '@/shared/ui/Input';
import { Modal } from '@/shared/ui/Modal';
import { PageLoading } from '@/shared/ui/PageLoading';
import { RequestError } from '@/shared/ui/RequestError';
import { Select } from '@/shared/ui/Select';
import { clientSchema, type ClientForm } from '../model/clientSchemas';
import type { ClientRow } from '../model/clientTypes';
import { useClientData } from '../model/useClientData';

interface ClientFormDialogProps {
  client: ClientRow | null;
  onClose: () => void;
  onSaved: () => void;
}

export function ClientFormDialog({ client, onClose, onSaved }: ClientFormDialogProps) {
  const { data, error, loading, reload } = useClientData(clientApi.trusts);
  const {
    register,
    control,
    setValue,
    setError,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ClientForm>({
    resolver: zodResolver(clientSchema),
    defaultValues: {
      clientId: client?.clientId ?? '',
      name: client?.name ?? '',
      trustRef: '',
      keyVersion: '',
    },
  });
  const clientId = useWatch({ control, name: 'clientId' });
  const versions =
    data?.filter(
      (option) =>
        option.clientId === clientId &&
        (!client?.trustAvailable || option.keyVersion !== client.keyVersion),
    ) ?? [];
  const submit = handleSubmit(async (values) => {
    try {
      if (client) await clientApi.changeTrust(client, values);
      else await clientApi.register(values);
      onSaved();
    } catch (failure) {
      setError('root', { message: failure instanceof Error ? failure.message : '保存失败' });
    }
  });
  const unavailable = !data?.length || (client !== null && !versions.length);

  return (
    <Modal
      open
      title={client ? '变更信任配置' : '登记接入方'}
      maxWidthClassName="max-w-md"
      description={
        client
          ? client.name + ' · 当前公钥版本 ' + client.keyVersion
          : '新登记的系统默认为停用，可先配置企业映射。'
      }
      onClose={() => {
        if (!isSubmitting) onClose();
      }}
      footer={
        <>
          <Button variant="secondary" disabled={isSubmitting} onClick={onClose}>
            取消
          </Button>
          <Button type="submit" form="client-form" loading={isSubmitting} disabled={unavailable}>
            {client ? '保存变更' : '确认登记'}
          </Button>
        </>
      }
    >
      {loading ? (
        <PageLoading />
      ) : error ? (
        <RequestError message={error} onRetry={reload} />
      ) : unavailable ? (
        <p role="status" className="text-sm text-zinc-500">
          {client
            ? '暂无可切换的公钥版本，请先在管理服务配置该系统的新版本。'
            : '暂无可用的信任配置，请先在管理服务登记签发方和公钥版本。'}
        </p>
      ) : (
        <form id="client-form" className="space-y-4" onSubmit={submit}>
          {!client && (
            <>
              <Field label="接入方名称" required error={errors.name?.message}>
                <Input invalid={!!errors.name} {...register('name')} maxLength={64} />
              </Field>
              <Field label="接入方标识" required error={errors.clientId?.message}>
                <Select
                  invalid={!!errors.clientId}
                  {...register('clientId', {
                    onChange: () => {
                      setValue('trustRef', '');
                      setValue('keyVersion', '');
                    },
                  })}
                >
                  <option value="">请选择接入方</option>
                  {[...new Set(data?.map((item) => item.clientId))].map((id) => (
                    <option key={id} value={id}>
                      {id}
                    </option>
                  ))}
                </Select>
              </Field>
            </>
          )}
          <Field
            label="信任配置"
            required
            error={errors.trustRef?.message || errors.keyVersion?.message}
          >
            <Select
              invalid={!!errors.trustRef || !!errors.keyVersion}
              disabled={!clientId}
              {...register('trustRef', {
                onChange: (event) => {
                  const profile = versions.find((item) => item.trustRef === event.target.value);
                  setValue('keyVersion', profile?.keyVersion ?? '', { shouldValidate: true });
                },
              })}
            >
              <option value="">请选择配置及公钥版本</option>
              {versions.map((option) => (
                <option key={option.trustRef} value={option.trustRef}>
                  {option.trustRef} · {option.keyVersion}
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
