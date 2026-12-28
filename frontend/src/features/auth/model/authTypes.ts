export interface LoginFormValues {
  tenantCode: string;
  username: string;
  password: string;
}

/** 登录方式仅用于客户端表单校验和输入提示，权限由服务端决定。 */
export type LoginVariant = 'platform' | 'enterprise';

export interface LoginResponse {
  token: string;
  userId: string;
  username: string;
  nickname: string;
  pwdResetRequired?: boolean;
}

export interface CurrentUser {
  id: string;
  username: string;
  nickname: string;
  phone?: string;
  /** 头像预签名 URL（无头像时为 undefined） */
  avatar?: string;
  deptId?: string;
  tenantId?: string;
  pwdResetRequired?: boolean;
  roles: string[];
  perms: string[];
}

export interface ChangePasswordPayload {
  oldPassword: string;
  newPassword: string;
}
