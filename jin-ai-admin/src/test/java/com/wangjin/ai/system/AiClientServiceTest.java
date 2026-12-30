package com.wangjin.ai.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangjin.ai.system.config.ClientTrustProperties;
import com.wangjin.ai.system.config.ClientTrustProperties.Profile;
import com.wangjin.ai.system.converter.AiClientConverter;
import com.wangjin.ai.system.mapper.AiClientMapper;
import com.wangjin.ai.system.mapper.AiClientMappingMapper;
import com.wangjin.ai.system.model.bo.ClientBinding;
import com.wangjin.ai.system.model.entity.AiClient;
import com.wangjin.ai.system.model.entity.AiClientMapping;
import com.wangjin.ai.system.model.form.AiClientForm;
import com.wangjin.ai.system.model.form.AiClientMappingForm;
import com.wangjin.ai.system.model.form.AiClientStatusForm;
import com.wangjin.ai.system.model.form.AiClientTrustForm;
import com.wangjin.ai.system.model.vo.AiClientCheckVO;
import com.wangjin.ai.system.model.vo.AiClientTrustVO;
import com.wangjin.ai.system.service.SysTenantService;
import com.wangjin.ai.system.service.impl.AiClientServiceImpl;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.result.ResultCode;
import com.wangjin.common.security.context.LoginUser;
import com.wangjin.common.security.context.UserContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AiClientServiceTest {

    private static final Profile V1 = new Profile("salon", "salon-v1", "urn:test:salon", "v1");
    private static final Profile V2 = new Profile("salon", "salon-v2", "urn:test:salon", "v2");
    private static final ClientBinding BINDING = new ClientBinding("salon", "1", 101L, "salon-v1", "v1");

    private final AiClientMapper clients = mock(AiClientMapper.class);
    private final AiClientMappingMapper mappings = mock(AiClientMappingMapper.class);
    private final SysTenantService tenants = mock(SysTenantService.class);
    private final AiClientConverter converter = Mappers.getMapper(AiClientConverter.class);
    private final AiClientServiceImpl service = serviceWith(V1, V2);
    private final AiClientForm form = new AiClientForm();

    @BeforeEach
    void setUp() {
        UserContext.set(LoginUser.builder().userId(7L).tenantId(1L).username("operator").build());
        form.setClientId("salon");
        form.setName("理发店");
        form.setTrustRef("salon-v1");
        form.setKeyVersion("v1");
    }

    @AfterEach
    void clearIdentity() {
        UserContext.clear();
    }

    private AiClientServiceImpl serviceWith(Profile... profiles) {
        return new AiClientServiceImpl(clients, mappings, converter,
                new ClientTrustProperties(List.of(profiles)), tenants);
    }

    @Test
    void registersDisabledAndExposesOnlyPublicMetadata() throws Exception {
        when(clients.appendAudit(any(), eq("REGISTER"), isNull(), isNull(), eq(7L), eq("operator")))
                .thenReturn(1);
        service.register(form);
        var captured = org.mockito.ArgumentCaptor.forClass(AiClient.class);
        verify(clients).insert(captured.capture());
        AiClient client = captured.getValue();
        assertThat(client.getStatus()).isZero();
        assertThat(client.getRevision()).isZero();
        ObjectMapper json = new ObjectMapper();
        assertThat(json.writeValueAsString(converter.toVO(client, true)))
                .contains("v1").doesNotContain("trustRef", "salon-v1", "issuer", "urn:test");
        assertThat(json.writeValueAsString(service.trustOptions())).doesNotContain("issuer", "urn:test");
    }

    @Test
    void rejectsAbsentConflictingOrForeignTrustBeforeSaving() {
        assertThat(new ClientTrustProperties(null).options()).isEmpty();
        assertThat(serviceWith(V1, V1).trustOptions()).isEmpty();
        assertThat(serviceWith(V1, new Profile("erp", "other", V1.issuer(), "v1")).trustOptions()).isEmpty();
        assertThat(serviceWith(V1, new Profile("erp", "salon-v1", "urn:test:erp", "v1")).trustOptions()).isEmpty();
        assertThat(serviceWith(new Profile("salon", "salon-v1", " ", "v1")).trustOptions()).isEmpty();
        assertThat(service.trustOptions()).containsExactly(new AiClientTrustVO("salon", "salon-v1", "v1"),
                new AiClientTrustVO("salon", "salon-v2", "v2"));
        assertThrows(BizException.class, () -> serviceWith().register(form));
        form.setClientId("erp");
        assertThrows(BizException.class, () -> service.register(form));
        verifyNoInteractions(clients, mappings);
    }

    @Test
    void rotatesWithAnAuditAndRejectsAStaleRevision() {
        AiClient row = converter.toEntity(form);
        row.setRevision(2);
        when(clients.selectOne(any())).thenReturn(row);
        when(clients.appendAudit(row, "CHANGE_TRUST", null, "v1", 7L, "operator")).thenReturn(1);
        AiClientTrustForm rotate = new AiClientTrustForm();
        rotate.setTrustRef("salon-v2");
        rotate.setKeyVersion("v2");
        rotate.setRevision(2);
        service.changeTrust(9L, rotate);
        assertThat(row.getRevision()).isEqualTo(3);
        assertThat(row.getTrustRef()).isEqualTo("salon-v2");
        assertThat(row.getKeyVersion()).isEqualTo("v2");
        assertThat(assertThrows(BizException.class, () -> service.changeTrust(9L, rotate)).getResultCode())
                .isEqualTo(ResultCode.DATABASE_PRIMARY_KEY_CONFLICT);
        verify(clients).updateById(row);
        verify(clients).appendAudit(row, "CHANGE_TRUST", null, "v1", 7L, "operator");
    }

    @Test
    void refusesActivationWithWithdrawnTrustButAllowsDisabling() {
        AiClient row = converter.toEntity(form);
        row.setRevision(0);
        row.setStatus(1);
        when(clients.selectOne(any())).thenReturn(row);
        when(clients.appendAudit(row, "DISABLE", null, null, 7L, "operator")).thenReturn(1);
        AiClientStatusForm change = new AiClientStatusForm();
        change.setRevision(0);
        change.setStatus(0);
        serviceWith().changeStatus(9L, change);
        assertThat(row.getStatus()).isZero();
        change.setRevision(1);
        change.setStatus(1);
        assertThrows(BizException.class, () -> serviceWith().changeStatus(9L, change));
        assertThat(row.getStatus()).isZero();
        verify(clients).updateById(row);
    }

    @Test
    void requiresExactlyOneActiveMappingAndCurrentTrust() {
        when(mappings.activeBindings(9L, "1")).thenReturn(List.of(BINDING));
        assertThat(service.checkMapping(9L, "1")).isEqualTo(new AiClientCheckVO("salon", "1", 101L, "v1"));
        assertThrows(BizException.class, () -> serviceWith(V2).checkMapping(9L, "1"));
        assertThrows(BizException.class, () -> service.checkMapping(9L, "missing"));
        when(mappings.activeBindings(9L, "1")).thenReturn(List.of(BINDING, BINDING));
        assertThrows(BizException.class, () -> service.checkMapping(9L, "1"));
    }

    @Test
    void mapsUniqueConstraintFailureToASafeConflictAndSkipsAudit() {
        AiClientMappingForm mapping = new AiClientMappingForm();
        mapping.setExternalTenantId("1");
        mapping.setTargetTenantId(101L);
        when(clients.selectOne(any())).thenReturn(converter.toEntity(form));
        when(mappings.insert(any(AiClientMapping.class))).thenThrow(new DuplicateKeyException("internal details"));
        BizException failure = assertThrows(BizException.class, () -> service.addMapping(9L, mapping));
        assertThat(failure.getResultCode()).isEqualTo(ResultCode.DATABASE_PRIMARY_KEY_CONFLICT);
        assertThat(failure.getMessage()).doesNotContain("internal details");
        verify(tenants).requireAvailableTenant(101L);
        verify(clients, never()).appendAudit(any(), any(), any(), any(), any(), any());
    }

    @Test
    void validatesRequiredFieldsAndReservedTarget() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertThat(validator.validate(form)).isEmpty();
            form.setTrustRef("https://example.invalid/key");
            assertThat(validator.validate(form)).hasSize(1);
            AiClientMappingForm mapping = new AiClientMappingForm();
            mapping.setExternalTenantId(" ");
            mapping.setTargetTenantId(1L);
            assertThat(validator.validate(mapping)).extracting(v -> v.getPropertyPath().toString())
                    .contains("externalTenantId", "targetTenantId");
            assertThat(validator.validate(new AiClientStatusForm())).hasSize(2);
        }
    }
}
