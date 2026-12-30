package com.wangjin.ai.auth.service;

import com.wangjin.ai.system.service.SysMenuService;
import com.wangjin.common.constant.SystemConstants;
import com.wangjin.common.security.context.UserContext;
import com.wangjin.common.security.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

/** 平台管理权限取当前账号授权与登录令牌的交集，目标企业头不能提升权限。 */
@Component
@RequiredArgsConstructor
public class ClientAccess {

    private final SysMenuService menus;

    public boolean current(String... actions) {
        if (!SystemConstants.DEFAULT_TENANT_ID.equals(UserContext.getTenantId()) || UserContext.getUserId() <= 0) {
            return false;
        }
        Set<String> current = menus.listClientPerms(UserContext.getUserId());
        for (String action : actions) {
            String permission = "ai:client:" + action;
            if (current.contains(permission) && SecurityUtils.getPermissions().contains(permission)) {
                return true;
            }
        }
        return false;
    }
}
