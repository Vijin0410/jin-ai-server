package com.wangjin.ai.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.wangjin.common.constant.SystemConstants;
import com.wangjin.common.enums.StatusEnum;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.result.ResultCode;
import com.wangjin.common.security.config.JwtProperties;
import com.wangjin.common.security.context.LoginUser;
import com.wangjin.common.security.util.JwtUtils;
import com.wangjin.ai.auth.model.form.ChangePasswordForm;
import com.wangjin.ai.auth.model.form.LoginForm;
import com.wangjin.ai.auth.model.vo.LoginVO;
import com.wangjin.ai.auth.service.AuthService;
import com.wangjin.ai.system.model.dto.UserAuthInfo;
import com.wangjin.ai.system.model.entity.SysTenant;
import com.wangjin.ai.system.model.vo.UserInfoVO;
import com.wangjin.ai.system.service.SysTenantService;
import com.wangjin.ai.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 认证服务：登录写入 tenantId / roles / dataScope，供租户行与数据权限拦截使用。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserService sysUserService;
    private final SysTenantService sysTenantService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    @Override
    public LoginVO login(LoginForm form) {
        Long tenantId = resolveTenantId(form.getTenantCode());
        UserAuthInfo auth = sysUserService.getUserAuthInfo(form.getUsername(), tenantId);
        // 不同企业可有同名账号。签发 JWT 前复核账号归属，对外统一失败提示，避免泄露企业或账号状态。
        if (auth == null || !tenantId.equals(auth.getTenantId())
                || !StatusEnum.ENABLE.getValue().equals(auth.getStatus())
                || !matchesPassword(form.getPassword(), auth.getPassword())) {
            throw loginFailed();
        }

        LoginUser loginUser = LoginUser.builder()
                .userId(auth.getUserId())
                .username(auth.getUsername())
                .nickname(auth.getNickname())
                .tenantId(tenantId)
                .deptId(auth.getDeptId())
                .dataScope(auth.getMaxDataScope())
                .dataScopeDeptIds(auth.getDataScopeDeptIds() == null ? Collections.emptySet() : auth.getDataScopeDeptIds())
                .roles(auth.getRoles() == null ? Collections.emptySet() : auth.getRoles())
                .permissions(auth.getPerms() == null ? Collections.emptySet() : auth.getPerms())
                .build();

        String token = JwtUtils.createToken(loginUser, jwtProperties.getSecret(), jwtProperties.getExpireSeconds());
        boolean needReset = sysUserService.isPasswordResetRequired(auth.getLastPasswordChangeTime());
        return new LoginVO(token, auth.getUserId(), auth.getUsername(), auth.getNickname(), needReset);
    }

    private Long resolveTenantId(String tenantCode) {
        // 仅兼容旧客户端省略编码。显式提交的企业编码查询失败时不能退回平台。
        String code = tenantCode == null ? "default" : tenantCode;
        SysTenant tenant = sysTenantService.getByCode(code);
        // 平台编码与平台 ID 必须一一对应，防止错误配置把企业账号解析到平台。
        if (tenant == null || tenant.getId() == null || !code.equals(tenant.getCode())
                || "default".equals(code) != SystemConstants.DEFAULT_TENANT_ID.equals(tenant.getId())) {
            throw loginFailed();
        }
        return tenant.getId();
    }

    private BizException loginFailed() {
        return new BizException(ResultCode.USERNAME_OR_PASSWORD_ERROR, "企业编码、用户名或密码错误");
    }

    @Override
    public UserInfoVO currentUser() {
        return sysUserService.getUserLoginInfo();
    }

    @Override
    public boolean changePassword(ChangePasswordForm form) {
        return sysUserService.changeOwnPassword(form.getOldPassword(), form.getNewPassword());
    }

    private boolean matchesPassword(String raw, String encoded) {
        if (StrUtil.isBlank(encoded)) {
            return false;
        }
        return passwordEncoder.matches(raw, encoded);
    }
}
