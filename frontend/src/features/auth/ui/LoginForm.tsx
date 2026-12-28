import { useEffect, useState } from 'react';
import { zodResolver } from '@hookform/resolvers/zod';
import { Building2, Eye, EyeOff, ArrowRight, LockKeyhole, ShieldCheck, User } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '@/shared/api/modules/authApi';
import { tenantApi } from '@/shared/api/modules/systemApi';
import { Button } from '@/shared/ui/Button';
import { Field } from '@/shared/ui/Field';
import { Input } from '@/shared/ui/Input';
import { Modal } from '@/shared/ui/Modal';
import { Select } from '@/shared/ui/Select';
import { useAuthStore } from '@/store/useAuthStore';
import {
  changePasswordSchema,
  loginSchema,
  type ChangePasswordSchemaValues,
  type LoginSchemaValues,
} from '@/features/auth/model/loginSchema';
import type { CurrentUser, LoginVariant } from '@/features/auth/model/authTypes';
import type { TenantLoginOption } from '@/features/system/model/dictTypes';

/**
 * 登录业务表单：
 * - tenant（租户工作台）：选择租户 + 账号密码；
 * - admin（平台管理）：仅账号密码，登录到默认租户。
 * 首次登录须改密时弹窗强制修改。
 */
type LoginLocationState = {
  from?: string;
};

function getErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '登录失败，请稍后重试';
}

function createInitialUser(loginUser: {
  userId: string;
  username: string;
  nickname: string;
  pwdResetRequired?: boolean;
}): CurrentUser {
  return {
    id: loginUser.userId,
    username: loginUser.username,
    nickname: loginUser.nickname,
    pwdResetRequired: Boolean(loginUser.pwdResetRequired),
    roles: [],
    perms: [],
  };
}

interface LoginFormProps {
  variant: LoginVariant;
}

export function LoginForm({ variant }: LoginFormProps) {
  const navigate = useNavigate();
  const location = useLocation();
  const setSession = useAuthStore((state) => state.setSession);
  const setUser = useAuthStore((state) => state.setUser);
  const clearSession = useAuthStore((state) => state.clearSession);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [forceReset, setForceReset] = useState(false);
  const [tokenCache, setTokenCache] = useState<string | null>(null);
  const [showPassword, setShowPassword] = useState(false);
  const [tenantOptions, setTenantOptions] = useState<TenantLoginOption[]>([]);
  const [tenantLoading, setTenantLoading] = useState(false);
  const locationState = location.state as LoginLocationState | null;
  const redirectTo =
    locationState?.from && locationState.from !== '/login' ? locationState.from : '/';

  const {
    formState: { errors, isSubmitting },
    handleSubmit,
    register,
    setValue,
    setError,
  } = useForm<LoginSchemaValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      tenantCode: '',
      username: '',
      password: '',
    },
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

  // 租户入口：拉取公开租户下拉，默认选中第一个（通常为默认租户）
  useEffect(() => {
    if (variant !== 'tenant') {
      return;
    }
    let active = true;
    setTenantLoading(true);
    tenantApi
      .optionsPublic()
      .then((options) => {
        if (!active) {
          return;
        }
        setTenantOptions(options ?? []);
        const fallback =
          options?.find((item) => item.value === 'default')?.value ??
          options?.[0]?.value ??
          'default';
        setValue('tenantCode', fallback, { shouldValidate: true });
      })
      .catch(() => {
        // 拉取失败时回退到手输默认租户编码
        if (active) {
          setTenantOptions([]);
          setValue('tenantCode', 'default');
        }
      })
      .finally(() => {
        if (active) {
          setTenantLoading(false);
        }
      });
    return () => {
      active = false;
    };
  }, [setValue, variant]);

  async function onSubmit(values: LoginSchemaValues): Promise<void> {
    if (tenantLoading) return;
    if (variant === 'tenant' && !values.tenantCode) {
      setError('tenantCode', { message: '请选择或输入租户编码' });
      return;
    }
    setSubmitError(null);
    try {
      const loginResponse = await authApi.login(values);
      setSession(loginResponse.token, createInitialUser(loginResponse));
      const currentUser = await authApi.me();
      setSession(loginResponse.token, currentUser);
      if (loginResponse.pwdResetRequired || currentUser.pwdResetRequired) {
        setTokenCache(loginResponse.token);
        setForceReset(true);
        resetPwd({ oldPassword: values.password, newPassword: '' });
        return;
      }
      navigate(redirectTo, { replace: true });
    } catch (error) {
      clearSession();
      setSubmitError(getErrorMessage(error));
    }
  }

  async function onChangePassword(values: ChangePasswordSchemaValues): Promise<void> {
    setSubmitError(null);
    try {
      await authApi.changePassword(values);
      const currentUser = await authApi.me();
      if (tokenCache) {
        setSession(tokenCache, { ...currentUser, pwdResetRequired: false });
      } else {
        setUser({ ...currentUser, pwdResetRequired: false });
      }
      setForceReset(false);
      navigate(redirectTo, { replace: true });
    } catch (error) {
      setSubmitError(getErrorMessage(error));
    }
  }

  const isAdmin = variant === 'admin';
  const headline = isAdmin ? '平台管理登录' : '登录工作台';
  const subtitle = isAdmin ? '使用管理员分配的账号登录。' : '请选择租户并输入账号密码。';

  return (
    <div className="w-full max-w-[380px]">
      <div className="mb-9">
        <h1 className="text-[30px] font-semibold tracking-tight sm:text-[32px]">{headline}</h1>
        <p className="mt-3 text-sm leading-6 text-zinc-500 dark:text-zinc-400">{subtitle}</p>
      </div>

      {submitError && !forceReset ? (
        <div className="mb-4 rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/50 dark:text-rose-300">
          {submitError}
        </div>
      ) : null}

      <form
        className="space-y-5 [&_input]:h-12 [&_input]:bg-white/80 [&_select]:h-12 [&_select]:bg-white/80 dark:[&_input]:bg-zinc-900 dark:[&_select]:bg-zinc-900"
        onSubmit={handleSubmit(onSubmit)}
      >
        {isAdmin ? null : (
          <Field error={errors.tenantCode?.message} label="所属租户" required>
            <div className="relative">
              <Building2 className="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-zinc-400" />
              {tenantLoading ? (
                <Select className="pl-9" disabled>
                  <option>正在加载租户…</option>
                </Select>
              ) : tenantOptions.length > 0 ? (
                <Select
                  className="pl-9"
                  invalid={Boolean(errors.tenantCode)}
                  {...register('tenantCode')}
                >
                  {tenantOptions.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </Select>
              ) : (
                <Input
                  invalid={Boolean(errors.tenantCode)}
                  className="pl-9"
                  placeholder="default"
                  {...register('tenantCode')}
                />
              )}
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
              autoComplete="current-password"
              className="px-9"
              invalid={Boolean(errors.password)}
              placeholder="请输入密码"
              type={showPassword ? 'text' : 'password'}
              {...register('password')}
            />
            <button
              aria-label={showPassword ? '隐藏密码' : '显示密码'}
              className="absolute right-2 top-1/2 inline-flex size-7 -translate-y-1/2 items-center justify-center rounded-md text-zinc-400 transition hover:bg-zinc-100 hover:text-zinc-600 dark:hover:bg-zinc-800"
              onClick={() => setShowPassword((current) => !current)}
              type="button"
            >
              {showPassword ? <EyeOff className="size-4" /> : <Eye className="size-4" />}
            </button>
          </div>
        </Field>

        <Button
          className="mt-2 h-12 w-full shadow-lg shadow-app-accent/15"
          disabled={tenantLoading}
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
        description="后台新建或重置的账号须先修改密码后才能继续使用。"
        footer={
          <>
            <Button
              onClick={() => {
                clearSession();
                setForceReset(false);
              }}
              variant="secondary"
            >
              退出登录
            </Button>
            <Button loading={pwdSubmitting} onClick={handlePwdSubmit(onChangePassword)}>
              确认修改
            </Button>
          </>
        }
        onClose={() => undefined}
        open={forceReset}
        title="首次登录请修改密码"
      >
        {submitError ? (
          <div className="mb-3 rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700">
            {submitError}
          </div>
        ) : null}
        <form className="space-y-4" onSubmit={handlePwdSubmit(onChangePassword)}>
          <Field error={pwdErrors.oldPassword?.message} label="原密码" required>
            <Input
              autoComplete="current-password"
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
          <button className="hidden" type="submit" />
        </form>
      </Modal>
    </div>
  );
}
