/** 登录前不获取任何组织列表。切换方式清空凭据，初次改密时重新输入原密码。 */
import { useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import { ArrowRight, Building2, Eye, EyeOff, LockKeyhole, ShieldCheck, User } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '@/shared/api/modules/authApi';
import { Button } from '@/shared/ui/Button';
import { Field } from '@/shared/ui/Field';
import { Input } from '@/shared/ui/Input';
import { Modal } from '@/shared/ui/Modal';
import { useAuthStore } from '@/store/useAuthStore';
import {
  changePasswordSchema,
  createLoginSchema,
  type ChangePasswordSchemaValues,
  type LoginSchemaValues,
} from '@/features/auth/model/loginSchema';
import type { LoginVariant } from '@/features/auth/model/authTypes';

const entryModes = [
  { value: 'platform', label: '平台登录' },
  { value: 'enterprise', label: '企业登录' },
] as const;

const blankLogin = { tenantCode: '', username: '', password: '' };

export function LoginForm() {
  const navigate = useNavigate();
  const location = useLocation();
  const setSession = useAuthStore((state) => state.setSession);
  const setUser = useAuthStore((state) => state.setUser);
  const clearSession = useAuthStore((state) => state.clearSession);
  const [variant, setVariant] = useState<LoginVariant>('platform');
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [forceReset, setForceReset] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const from = (location.state as { from?: string } | null)?.from;
  const redirectTo = from?.startsWith('/system/') ? from : '/';

  const {
    formState: { errors, isSubmitting },
    handleSubmit,
    register,
    reset,
    resetField,
  } = useForm<LoginSchemaValues>({
    resolver: zodResolver(createLoginSchema(variant)),
    defaultValues: blankLogin,
  });

  const {
    formState: { errors: pwdErrors, isSubmitting: pwdSubmitting },
    handleSubmit: handlePwdSubmit,
    register: registerPwd,
    reset: resetPwd,
  } = useForm<ChangePasswordSchemaValues>({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: { oldPassword: '', newPassword: '' },
  });

  function changeEntry(next: LoginVariant) {
    if (isSubmitting || forceReset) return;
    setVariant(next);
    setSubmitError(null);
    setShowPassword(false);
    reset(blankLogin);
  }

  async function onSubmit(values: LoginSchemaValues) {
    if (forceReset || isSubmitting) return;
    setSubmitError(null);
    setShowPassword(false);
    try {
      const session = await authApi.login(values);
      setSession(session.token, {
        id: session.userId,
        username: session.username,
        nickname: session.nickname,
        roles: [],
        perms: [],
        pwdResetRequired: session.pwdResetRequired,
      });
      const current = await authApi.me();
      setUser(current);
      if (session.pwdResetRequired || current.pwdResetRequired) {
        resetPwd();
        setForceReset(true);
        return;
      }
      navigate(redirectTo, { replace: true });
    } catch (error) {
      clearSession();
      setSubmitError(error instanceof Error ? error.message : '登录失败，请稍后重试');
    } finally {
      resetField('password');
    }
  }

  function exitReset() {
    if (pwdSubmitting) return;
    clearSession();
    resetPwd();
    setForceReset(false);
    setSubmitError(null);
  }

  async function onChangePassword(values: ChangePasswordSchemaValues) {
    setSubmitError(null);
    try {
      await authApi.changePassword(values);
      resetPwd();
      const current = await authApi.me();
      setUser(current);
      setForceReset(false);
      navigate(redirectTo, { replace: true });
    } catch (error) {
      setSubmitError(error instanceof Error ? error.message : '修改密码失败，请稍后重试');
    }
  }

  return (
    <div className="w-full max-w-[380px]">
      <h1 className="text-3xl font-semibold tracking-tight">登录 Jin AI</h1>
      <fieldset
        disabled={isSubmitting || forceReset}
        className="mt-7 mb-6 flex rounded-xl bg-app-paper p-1 dark:bg-zinc-900"
      >
        <legend className="sr-only">选择登录方式</legend>
        {entryModes.map(({ value, label }) => (
          <label key={value} className="flex-1 cursor-pointer">
            <input
              className="peer sr-only"
              type="radio"
              name="loginMode"
              checked={variant === value}
              onChange={() => changeEntry(value)}
              value={value}
            />
            <span className="block rounded-lg py-2.5 text-center text-sm font-medium text-zinc-500 transition peer-checked:bg-white peer-checked:text-app-accent peer-checked:shadow-sm peer-focus-visible:ring-2 peer-focus-visible:ring-app-accent dark:text-zinc-400 dark:peer-checked:bg-zinc-800 dark:peer-checked:text-violet-300">
              {label}
            </span>
          </label>
        ))}
      </fieldset>
      <p className="mb-6 text-sm leading-6 text-zinc-500 dark:text-zinc-400">
        {variant === 'platform'
          ? '使用平台账号登录。企业成员请切换至企业登录。'
          : '请输入管理员提供的企业编码和你的账号信息。'}
      </p>
      {submitError && !forceReset && (
        <div
          role="alert"
          className="mb-4 rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/50 dark:text-rose-300"
        >
          {submitError}
        </div>
      )}

      <form key={variant} className="space-y-5 [&_input]:h-12" onSubmit={handleSubmit(onSubmit)}>
        {variant === 'enterprise' && (
          <Field error={errors.tenantCode?.message} label="企业编码" required>
            <div className="relative">
              <Building2 className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-zinc-400" />
              <Input
                autoComplete="off"
                autoCapitalize="none"
                spellCheck={false}
                className="pl-9"
                invalid={Boolean(errors.tenantCode)}
                placeholder="请输入企业编码"
                {...register('tenantCode')}
              />
            </div>
          </Field>
        )}
        <Field error={errors.username?.message} label="用户名" required>
          <div className="relative">
            <User className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-zinc-400" />
            <Input
              autoComplete="username"
              className="pl-9"
              invalid={Boolean(errors.username)}
              placeholder="请输入用户名"
              {...register('username')}
            />
          </div>
        </Field>
        <Field error={errors.password?.message} label="密码" required>
          <div className="relative">
            <LockKeyhole className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-zinc-400" />
            <Input
              autoComplete="off"
              className="px-9"
              invalid={Boolean(errors.password)}
              placeholder="请输入密码"
              type={showPassword ? 'text' : 'password'}
              {...register('password')}
            />
            <button
              aria-label={showPassword ? '隐藏密码' : '显示密码'}
              className="absolute right-2 top-1/2 inline-flex size-7 -translate-y-1/2 cursor-pointer items-center justify-center rounded-md text-zinc-400 transition hover:bg-zinc-100 hover:text-zinc-600 dark:hover:bg-zinc-800"
              onClick={() => setShowPassword((current) => !current)}
              type="button"
            >
              {showPassword ? <EyeOff className="size-4" /> : <Eye className="size-4" />}
            </button>
          </div>
        </Field>

        <Button
          className="mt-2 h-12 w-full shadow-lg shadow-app-accent/15"
          disabled={forceReset}
          loading={isSubmitting}
          type="submit"
        >
          登录 <ArrowRight className="size-4" />
        </Button>
      </form>
      <p className="mt-6 flex items-center justify-center gap-1.5 text-xs text-zinc-500 dark:text-zinc-400">
        <ShieldCheck className="size-3.5 text-zinc-400" />
        首次登录需修改初始密码
      </p>

      <Modal
        description="请重新输入原密码并设置新密码，修改后即可继续。"
        footer={
          <>
            <Button onClick={exitReset} disabled={pwdSubmitting} variant="secondary">
              退出登录
            </Button>
            <Button loading={pwdSubmitting} type="submit" form="change-password">
              确认修改
            </Button>
          </>
        }
        onClose={exitReset}
        open={forceReset}
        maxWidthClassName="max-w-md"
        title="首次登录请修改密码"
      >
        {submitError && (
          <div
            role="alert"
            className="mb-3 rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/50 dark:text-rose-300"
          >
            {submitError}
          </div>
        )}
        <form
          id="change-password"
          className="space-y-4"
          onSubmit={handlePwdSubmit(onChangePassword)}
        >
          <Field error={pwdErrors.oldPassword?.message} label="原密码" required>
            <Input
              autoComplete="off"
              type="password"
              invalid={Boolean(pwdErrors.oldPassword)}
              {...registerPwd('oldPassword')}
            />
          </Field>
          <Field error={pwdErrors.newPassword?.message} label="新密码" required>
            <Input
              autoComplete="new-password"
              type="password"
              invalid={Boolean(pwdErrors.newPassword)}
              placeholder="至少 6 位"
              {...registerPwd('newPassword')}
            />
          </Field>
        </form>
      </Modal>
    </div>
  );
}
