import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { tenantApi, type TenantPageVO } from '@/shared/api/modules/systemApi';
import { tenantSchema, type TenantValues } from '@/features/system/model/tenantSchemas';
import { useAuthStore } from '@/store/useAuthStore';
import { Table } from '@/shared/ui/Table';
import { Input } from '@/shared/ui/Input';
import { Field } from '@/shared/ui/Field';
import { Button } from '@/shared/ui/Button';
import { Modal } from '@/shared/ui/Modal';
import { Pagination } from '@/shared/ui/Pagination';
import { ConfirmDialog } from '@/shared/ui/ConfirmDialog';
import { Select } from '@/shared/ui/Select';
import { useDebounce } from '@/shared/hooks/useDebounce';
export function TenantPage() {
  const allowed = useAuthStore((s) => s.hasPermission);
  const [rows, setRows] = useState<TenantPageVO[]>([]);
  const [keyword, setKeyword] = useState('');
  const query = useDebounce(keyword, 350);
  const [pageNum, setPage] = useState(1);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [editing, setEditing] = useState<TenantPageVO | null | undefined>(undefined);
  const [deleting, setDeleting] = useState<TenantPageVO | null>(null);
  const {
    register,
    reset,
    setError: setFieldError,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<TenantValues>({
    resolver: zodResolver(tenantSchema),
    defaultValues: { name: '', code: '', contact: '', phone: '', status: 1 },
  });
  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await tenantApi.list({ pageNum, pageSize: 10, keywords: query });
      setRows(data.list);
      setTotal(data.total);
    } catch (e) {
      setError(e instanceof Error ? e.message : '加载失败');
    } finally {
      setLoading(false);
    }
  }, [pageNum, query]);
  useEffect(() => {
    void load();
  }, [load]);
  const open = (row: TenantPageVO | null) => {
    setError('');
    setEditing(row);
    reset({
      name: row?.name ?? '',
      code: row?.code ?? '',
      contact: row?.contact ?? '',
      phone: row?.phone ?? '',
      status: row?.status === 0 ? 0 : 1,
      expireDate: row?.expireTime?.slice(0, 10) ?? '',
      expireTime: row?.expireTime?.slice(11, 19) ?? '',
      remark: row?.remark ?? '',
    });
  };
  const save = handleSubmit(async (values) => {
    if (editing?.code !== 'default' && values.code.toLowerCase() === 'default') {
      setFieldError('code', { message: 'default 为平台保留编码' });
      return;
    }
    const payload = {
      name: values.name,
      code: values.code,
      status: values.status,
      contact: values.contact?.trim() || null,
      phone: values.phone?.trim() || null,
      remark: values.remark?.trim() || null,
      expireTime: values.expireDate
        ? `${values.expireDate} ${values.expireTime || '23:59:59'}${values.expireTime?.length === 5 ? ':00' : ''}`
        : null,
    };
    try {
      if (editing) await tenantApi.update(editing.id, payload);
      else await tenantApi.create(payload);
      setEditing(undefined);
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : '保存失败');
    }
  });
  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold">企业管理</h1>
        {allowed('system:tenant:add') && <Button onClick={() => open(null)}>开通企业</Button>}
      </div>
      <Input
        clearable
        placeholder="搜索企业名称或编码"
        value={keyword}
        onChange={(e) => {
          setKeyword(e.target.value);
          setPage(1);
        }}
      />
      {error && (
        <p role="alert" className="text-sm text-danger">
          {error}
        </p>
      )}
      <Table
        loading={loading}
        data={rows}
        rowKey={(r) => r.id}
        columns={[
          { title: '名称', render: (r) => r.name },
          { title: '编码', render: (r) => r.code },
          { title: '状态', render: (r) => (r.status === 1 ? '启用' : '禁用') },
          { title: '联系人', render: (r) => r.contact || '暂无' },
          {
            title: '操作',
            render: (r) => (
              <div className="flex gap-2">
                {allowed('system:tenant:edit') && (
                  <Button variant="ghost" onClick={() => open(r)}>
                    编辑
                  </Button>
                )}
                {r.id !== '1' && allowed('system:tenant:delete') && (
                  <Button variant="ghost" onClick={() => setDeleting(r)}>
                    删除
                  </Button>
                )}
              </div>
            ),
          },
        ]}
      />
      <Pagination pageNum={pageNum} pageSize={10} total={total} onChange={setPage} />
      <Modal
        open={editing !== undefined}
        onClose={() => setEditing(undefined)}
        title={editing ? '编辑企业' : '开通企业'}
        footer={
          <Button loading={isSubmitting} onClick={() => void save()}>
            保存
          </Button>
        }
      >
        <form className="space-y-4" onSubmit={save}>
          {(['name', 'code', 'contact', 'phone'] as const).map((name, i) => (
            <Field
              key={name}
              label={['企业名称', '企业编码', '联系人', '手机号'][i]}
              error={errors[name]?.message}
              required={i < 2}
            >
              <Input
                readOnly={name === 'code' && editing?.code === 'default'}
                invalid={Boolean(errors[name])}
                {...register(name)}
              />
            </Field>
          ))}
          <Field label="状态">
            <Select {...register('status', { valueAsNumber: true })}>
              <option value="1">启用</option>
              <option value="0">禁用</option>
            </Select>
          </Field>
          <Field label="到期日期" error={errors.expireDate?.message}>
            <Input type="date" {...register('expireDate')} />
          </Field>
          <Field label="到期时刻" error={errors.expireTime?.message}>
            <Input type="time" step="1" {...register('expireTime')} />
          </Field>
          <Field label="备注" error={errors.remark?.message}>
            <Input {...register('remark')} />
          </Field>
          {editing === null && (
            <p className="text-sm text-zinc-500">
              将创建 admin 管理员账号，初始密码由部署配置决定，首次登录须修改。
            </p>
          )}
          {error && (
            <p role="alert" className="text-sm text-danger">
              {error}
            </p>
          )}
          <button type="submit" className="hidden" />
        </form>
      </Modal>
      <ConfirmDialog
        open={deleting !== null}
        title="删除企业"
        description="删除后该企业账号将无法登录，请确认。"
        onCancel={() => setDeleting(null)}
        onConfirm={async () => {
          if (!deleting) return;
          try {
            await tenantApi.remove([deleting.id]);
            setDeleting(null);
            await load();
          } catch (e) {
            setError(e instanceof Error ? e.message : '删除失败');
            setDeleting(null);
          }
        }}
      />
    </div>
  );
}
