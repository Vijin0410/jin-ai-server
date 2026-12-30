import { z } from 'zod';

const trustFields = {
  trustRef: z
    .string()
    .min(1, '请选择信任配置')
    .regex(/^[a-z][a-z0-9_-]{0,63}$/, '信任配置别名格式不正确'),
  keyVersion: z
    .string()
    .min(1, '请选择公钥版本')
    .regex(/^[A-Za-z0-9][A-Za-z0-9_.-]{0,31}$/, '公钥版本格式不正确'),
};

export const clientSchema = z.object({
  clientId: z
    .string()
    .min(1, '请选择接入方标识')
    .regex(/^[a-z][a-z0-9_-]{0,63}$/, '接入方标识格式不正确'),
  name: z.string().trim().min(1, '接入方名称不能为空').max(64, '接入方名称最多64个字符'),
  ...trustFields,
});

export const mappingSchema = z.object({
  externalTenantId: z
    .string()
    .trim()
    .min(1, '外部企业号不能为空')
    .regex(
      /^[A-Za-z0-9][A-Za-z0-9_.-]{0,63}$/,
      '外部企业号须以字母或数字开头，最多64位，可含点、短横线和下划线',
    ),
  targetTenantId: z
    .string()
    .regex(/^[1-9]\d{0,18}$/, '请选择目标企业')
    .refine((v) => v !== '1', '请选择目标企业'),
});

export type ClientForm = z.infer<typeof clientSchema>;
export type MappingForm = z.infer<typeof mappingSchema>;
