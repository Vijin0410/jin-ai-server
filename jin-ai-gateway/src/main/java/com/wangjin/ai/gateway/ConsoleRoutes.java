package com.wangjin.ai.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/** 仅接管已知的管理端页面，保留后端路由和未知接口真实的 HTTP 状态。 */
@Configuration(proxyBeanMethods = false)
class ConsoleRoutes {

    @Bean
    RouterFunction<ServerResponse> consolePages() {
        var index = new ClassPathResource("static/index.html");
        var pages = RouterFunctions.route();
        for (String path : new String[]{"/", "/login", "/forbidden", "/system/{page}"}) {
            pages.GET(path, request -> index.exists()
                    ? ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(index)
                    : ServerResponse.notFound().build());
        }
        return pages.build();
    }
}
