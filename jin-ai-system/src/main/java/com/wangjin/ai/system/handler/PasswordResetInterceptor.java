package com.wangjin.ai.system.handler;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.security.context.UserContext;
import com.wangjin.ai.system.service.SysUserService;
import com.wangjin.ai.system.util.TenantContextRunner;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
/** 防止跳过前端改密弹窗直接调用管理 API。 */
@Component
@RequiredArgsConstructor
public class PasswordResetInterceptor implements HandlerInterceptor {
    private final SysUserService users;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (UserContext.get() == null) return true;
        // 平台切到目标租户后，账号状态仍属于登录租户。
        var user = TenantContextRunner.run(UserContext.getTenantId(),
                () -> users.getById(UserContext.getUserId()));
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) throw new BizException("账号不存在或已停用");
        if (users.isPasswordResetRequired(user.getLastPasswordChangeTime())) throw new BizException("请先修改初始密码");
        return true;
    }
}
