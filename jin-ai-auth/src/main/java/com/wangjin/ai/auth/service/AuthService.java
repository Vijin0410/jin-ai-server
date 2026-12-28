package com.wangjin.ai.auth.service;

import com.wangjin.ai.auth.model.form.ChangePasswordForm;
import com.wangjin.ai.auth.model.form.LoginForm;
import com.wangjin.ai.auth.model.vo.LoginVO;
import com.wangjin.ai.system.model.vo.UserInfoVO;

/**
 * 认证服务。
 */
public interface AuthService {

    LoginVO login(LoginForm form);

    UserInfoVO currentUser();

    boolean changePassword(ChangePasswordForm form);
}
