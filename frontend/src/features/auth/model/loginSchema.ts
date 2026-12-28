import { z } from 'zod';
import type { LoginVariant } from '@/features/auth/model/authTypes';

const enterpriseCode = z
  .string()
  .trim()
  .min(1, '请输入企业编码')
  .max(64, '企业编码不能超过 64 个字符')
  .refine((code) => code.toLowerCase() !== 'default', '平台账号请使用平台登录');

const password = z.string().refine((value) => value.trim().length > 0, '请输入密码');

/** 平台固定提交保留编码。密码只校验非空，原样发送，避免改变用户设置的值。 */
export function createLoginSchema(variant: LoginVariant) {
  return z.object({
    tenantCode: variant === 'platform' ? z.string().transform(() => 'default') : enterpriseCode,
    username: z.string().trim().min(1, '请输入用户名'),
    password,
  });
}

export type LoginSchemaValues = z.infer<ReturnType<typeof createLoginSchema>>;

export const changePasswordSchema = z.object({
  oldPassword: z.string().refine((value) => value.trim().length > 0, '请输入原密码'),
  newPassword: z
    .string()
    .min(6, '新密码至少 6 位')
    .refine((value) => value.trim().length > 0, '新密码不能为空'),
});

export type ChangePasswordSchemaValues = z.infer<typeof changePasswordSchema>;
