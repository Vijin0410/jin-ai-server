package com.wangjin.ai.auth;

import com.wangjin.ai.auth.model.form.LoginForm;
import com.wangjin.ai.auth.model.vo.LoginVO;
import com.wangjin.ai.auth.service.impl.AuthServiceImpl;
import com.wangjin.ai.system.model.dto.UserAuthInfo;
import com.wangjin.ai.system.model.entity.SysTenant;
import com.wangjin.ai.system.service.SysTenantService;
import com.wangjin.ai.system.service.SysUserService;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.result.ResultCode;
import com.wangjin.common.security.config.JwtProperties;
import com.wangjin.common.security.util.JwtUtils;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthLoginTest {

    private final SysTenantService tenants = mock(SysTenantService.class);
    private final SysUserService users = mock(SysUserService.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final JwtProperties jwt = new JwtProperties();
    private final AuthServiceImpl service = new AuthServiceImpl(users, tenants, encoder, jwt);
    private final LoginForm form = new LoginForm();

    @BeforeEach
    void setUp() {
        jwt.setSecret(UUID.randomUUID().toString());
        form.setUsername("admin");
        form.setPassword(UUID.randomUUID().toString());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"default", " default "})
    void platformLoginAcceptsAnOmittedCodeOrDefault(String code) {
        form.setTenantCode(code);
        givenAccount("default", 1L);
        assertSignedTenant(service.login(form), 1L);
    }

    @Test
    void enterpriseLoginUsesTrimmedCodeAndRequiresInitialReset() {
        form.setTenantCode("  salon  ");
        givenAccount("salon", 8L);
        when(users.isPasswordResetRequired(null)).thenReturn(true);

        LoginVO login = service.login(form);

        assertSignedTenant(login, 8L);
        assertThat(login.getPwdResetRequired()).isTrue();
    }

    @Test
    void blankAndOversizedEnterpriseCodesAreInvalidAfterTrimming() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            form.setTenantCode("  ");
            assertThat(validator.validate(form)).hasSize(1);
            form.setTenantCode(" " + "x".repeat(64) + " ");
            assertThat(validator.validate(form)).isEmpty();
            form.setTenantCode("x".repeat(65));
            assertThat(validator.validate(form)).hasSize(1);
        }
    }

    @Test
    void unavailableTenantNeverFallsBackToAnotherOrganization() {
        form.setTenantCode("unavailable");
        assertLoginFailed();
        verifyNoInteractions(users, encoder);
    }

    @Test
    void reservedPlatformCodeAndIdMustMatchEachOther() {
        form.setTenantCode("default");
        givenAccount("default", 8L);
        assertLoginFailed();
        form.setTenantCode("salon");
        givenAccount("salon", 1L);
        assertLoginFailed();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {1L, 9L})
    void rejectsMissingOrMismatchedUserTenant(Long returnedTenantId) {
        form.setTenantCode("salon");
        givenAccount("salon", 8L).setTenantId(returnedTenantId);
        assertLoginFailed();
    }

    @Test
    void userAndCredentialFailuresHaveTheSameResponseAsUnavailableTenant() {
        form.setTenantCode("salon");
        UserAuthInfo user = givenAccount("salon", 8L);
        user.setStatus(0);
        assertLoginFailed();
        user.setStatus(1);
        form.setPassword(UUID.randomUUID().toString());
        assertLoginFailed();
        when(users.getUserAuthInfo("admin", 8L)).thenReturn(null);
        assertLoginFailed();
    }

    private UserAuthInfo givenAccount(String code, Long tenantId) {
        SysTenant tenant = new SysTenant();
        tenant.setCode(code);
        tenant.setId(tenantId);
        when(tenants.getByCode(code)).thenReturn(tenant);

        UserAuthInfo user = new UserAuthInfo();
        user.setUserId(42L);
        user.setTenantId(tenantId);
        user.setUsername("admin");
        user.setPassword("encoded");
        user.setStatus(1);
        when(users.getUserAuthInfo("admin", tenantId)).thenReturn(user);
        when(encoder.matches(form.getPassword(), user.getPassword())).thenReturn(true);
        return user;
    }

    private void assertSignedTenant(LoginVO login, Long expectedTenantId) {
        var claims = JwtUtils.parseToken(login.getToken(), jwt.getSecret());
        assertThat(JwtUtils.toLoginUser(claims).getTenantId()).isEqualTo(expectedTenantId);
    }

    private void assertLoginFailed() {
        BizException error = assertThrows(BizException.class, () -> service.login(form));
        assertThat(error.getResultCode()).isEqualTo(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        assertThat(error).hasMessage("企业编码、用户名或密码错误");
    }
}
