package com.wangjin.ai.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutesTest {

    @Test
    void loadsOnlyAdminAndRuntimeHealthRoutes(@Autowired RouteLocator locator) {
        var routes = locator.getRoutes().collectList().block(Duration.ofSeconds(5));
        assertThat(routes).extracting(route -> route.getId())
                .containsExactlyInAnyOrder("admin-api", "runtime-health");
    }

    @Test
    void keepsApisSeparateFromConsolePages(@Autowired WebTestClient client) {
        client.get().uri("/api/unknown").exchange().expectStatus().isNotFound();
        client.get().uri("/runtime/chat").exchange().expectStatus().isNotFound();
        client.get().uri("/actuator/health").exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("UP");
        for (String path : new String[]{"/system/tenants", "/system/clients"}) {
            var response = client.get().uri(path).exchange();
            if (new ClassPathResource("static/index.html").exists()) {
                response.expectStatus().isOk().expectBody(String.class)
                        .value(html -> assertThat(html).contains("id=\"root\""));
            } else {
                response.expectStatus().isNotFound();
            }
        }
    }
}
