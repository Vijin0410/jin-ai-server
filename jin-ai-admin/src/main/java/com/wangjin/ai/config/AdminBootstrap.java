package com.wangjin.ai.config;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangjin.ai.system.model.entity.SysUser;
import com.wangjin.ai.system.service.SysUserService;
import com.wangjin.ai.system.cache.SystemCacheService;
import com.wangjin.ai.system.util.TenantContextRunner;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
/** 仅在管理员尚未设置密码时初始化；重启不会覆盖已修改的密码。 */
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {
    private final SysUserService users;
    private final Environment env;
    private final SystemCacheService cache;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        TenantContextRunner.run(1L, () -> {
            SysUser admin = users.getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
            if (admin != null && "!UNINITIALIZED!".equals(admin.getPassword())) {
                String password = env.getRequiredProperty("ADMIN_INITIAL_PASSWORD");
                if (password.length() < 12) throw new IllegalStateException("ADMIN_INITIAL_PASSWORD 至少12位");
                users.updatePassword(admin.getId(), password);
            }
            return true;
        });
        cache.refreshAll();
    }
}
