package com.wangjin.ai;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
/** 管理服务启动入口；框架通过自动配置装配，业务包保留在 com.wangjin 下。 */
@SpringBootApplication(scanBasePackages = "com.wangjin", exclude = UserDetailsServiceAutoConfiguration.class)
@MapperScan("com.wangjin.ai.**.mapper")
public class JinAiAdminApplication {
    public static void main(String[] args) { SpringApplication.run(JinAiAdminApplication.class, args); }
}
