package com.wangjin.ai.auth;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.auth.service.ClientAccess;
import com.wangjin.ai.handler.AdminAccessDeniedHandler;
import com.wangjin.ai.system.controller.AiClientController;
import com.wangjin.ai.system.model.form.AiClientForm;
import com.wangjin.ai.system.model.query.AiClientPageQuery;
import com.wangjin.ai.system.model.vo.AiClientCheckVO;
import com.wangjin.ai.system.service.AiClientService;
import com.wangjin.ai.system.service.SysMenuService;
import com.wangjin.common.security.context.LoginUser;
import com.wangjin.common.security.context.TenantContext;
import com.wangjin.common.security.context.UserContext;
import com.wangjin.common.web.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClientAccessTest {

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class MethodSecurity {
    }

    private final SysMenuService menus = mock(SysMenuService.class);
    private final AiClientService service = mock(AiClientService.class);
    private final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();

    private AiClientController controller() {
        context.registerBean(SysMenuService.class, () -> menus);
        context.registerBean(AiClientService.class, () -> service);
        context.register(MethodSecurity.class, ClientAccess.class, AiClientController.class);
        context.refresh();
        return context.getBean(AiClientController.class);
    }

    private void signIn(long tenantId, String... permissions) {
        UserContext.set(LoginUser.builder().userId(7L).tenantId(tenantId).permissions(Set.of(permissions)).build());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "operator", null, AuthorityUtils.createAuthorityList(permissions)));
    }

    @AfterEach
    void tearDown() {
        context.close();
        UserContext.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void targetHeaderCannotTurnAnEnterpriseLoginIntoAPlatformAccount() {
        var endpoint = controller();
        signIn(101, "ai:client:list");
        try (var ignored = TenantContext.use(1L)) {
            assertThrows(AccessDeniedException.class, () -> endpoint.page(new AiClientPageQuery()));
        }
        verifyNoInteractions(service, menus);
    }

    @Test
    void readOnlyGrantDoesNotAllowWritesAndRevocationAppliesToExistingTokens() {
        var endpoint = controller();
        signIn(1, "ai:client:list");
        when(menus.listClientPerms(7L)).thenReturn(Set.of("ai:client:list"));
        when(service.page(any())).thenReturn(new Page<>());
        var query = new AiClientPageQuery();
        endpoint.page(query);
        assertThrows(AccessDeniedException.class, () -> endpoint.register(new AiClientForm()));
        assertThrows(AccessDeniedException.class, endpoint::trustOptions);
        assertThrows(AccessDeniedException.class, endpoint::targets);
        when(menus.listClientPerms(7L)).thenReturn(Set.of());
        assertThrows(AccessDeniedException.class, () -> endpoint.page(query));
        verify(service).page(query);
    }

    @Test
    void validatesRegistrationAndChecksMappingThroughHttp() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(controller())
                .setControllerAdvice(new AdminAccessDeniedHandler(), new GlobalExceptionHandler()).build();
        signIn(1, "ai:client:list", "ai:client:add");
        when(menus.listClientPerms(7L)).thenReturn(Set.of("ai:client:list", "ai:client:add"));
        when(service.checkMapping(9L, "1")).thenReturn(new AiClientCheckVO("salon", "1", 101L, "v1"));
        mvc.perform(post("/api/v1/ai/clients/add").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientId":"salon","name":"理发店","trustRef":"unlisted URL"}
                                """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("A0400"));
        mvc.perform(get("/api/v1/ai/clients/9/mappings/check").param("externalTenantId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("00000"))
                .andExpect(jsonPath("$.data.clientId").value("salon"))
                .andExpect(jsonPath("$.data.keyVersion").value("v1"))
                .andExpect(jsonPath("$.data.trustRef").doesNotExist());
        mvc.perform(get("/api/v1/ai/clients/9/audits/page"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("A0301"));
    }

    @Test
    void trustOptionsRequireTheSamePermissionInBothGrants() {
        var endpoint = controller();
        signIn(1, "ai:client:add");
        when(menus.listClientPerms(7L)).thenReturn(Set.of("ai:client:edit"));
        assertThrows(AccessDeniedException.class, endpoint::trustOptions);
        signIn(1, "ai:client:edit");
        endpoint.trustOptions();
        verify(service).trustOptions();
    }
}
