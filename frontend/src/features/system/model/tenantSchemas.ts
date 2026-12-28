import { z } from 'zod';
export const tenantSchema = z.object({
  name: z.string().trim().min(1, '企业名称不能为空').max(64, '企业名称最多64字'),
  code: z.string().trim().min(1, '企业编码不能为空').max(64, '企业编码最多64字'),
  contact: z.string().trim().max(64).optional(),
  phone: z
    .string()
    .trim()
    .refine((v) => !v || /^1[3-9]\d{9}$/.test(v), '手机号格式不正确'),
  status: z.union([z.literal(0), z.literal(1)]),
  expireDate: z.string().optional(),
  expireTime: z.string().optional(),
  remark: z.string().max(255, '备注最多255字').optional(),
});
export type TenantValues = z.infer<typeof tenantSchema>;
