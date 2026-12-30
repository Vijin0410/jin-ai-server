package com.wangjin.ai.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.config.ClientTrustProperties;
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
import com.wangjin.ai.system.model.query.AdminPageQuery;
import com.wangjin.ai.system.model.query.AiClientPageQuery;
import com.wangjin.ai.system.model.vo.AiClientAuditVO;
import com.wangjin.ai.system.model.vo.AiClientCheckVO;
import com.wangjin.ai.system.model.vo.AiClientMappingVO;
import com.wangjin.ai.system.model.vo.AiClientTargetVO;
import com.wangjin.ai.system.model.vo.AiClientTrustVO;
import com.wangjin.ai.system.model.vo.AiClientVO;
import com.wangjin.ai.system.service.AiClientService;
import com.wangjin.ai.system.service.SysTenantService;
import com.wangjin.common.exception.BizException;
import com.wangjin.common.result.ResultCode;
import com.wangjin.common.security.context.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AiClientServiceImpl implements AiClientService {

    private final AiClientMapper clients;
    private final AiClientMappingMapper mappings;
    private final AiClientConverter converter;
    private final ClientTrustProperties trust;
    private final SysTenantService tenants;

    @Override
    public IPage<AiClientVO> page(AiClientPageQuery query) {
        String keywords = query.getKeywords();
        Page<AiClient> rows = clients.selectPage(new Page<>(query.getPageNum(), query.getPageSize()),
                new LambdaQueryWrapper<AiClient>()
                        .and(StringUtils.hasText(keywords), group -> group.like(AiClient::getName, keywords)
                                .or().like(AiClient::getClientId, keywords))
                        .eq(query.getStatus() != null, AiClient::getStatus, query.getStatus())
                        .orderByDesc(AiClient::getId));
        Set<AiClientTrustVO> available = Set.copyOf(trust.options());
        return rows.convert(client -> converter.toVO(client, available.contains(
                new AiClientTrustVO(client.getClientId(), client.getTrustRef(), client.getKeyVersion()))));
    }

    @Override
    public List<AiClientTrustVO> trustOptions() {
        return trust.options();
    }

    @Override
    public List<AiClientTargetVO> targets() {
        return clients.listTargets();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(AiClientForm form) {
        requireTrust(form.getClientId(), form.getTrustRef(), form.getKeyVersion());
        AiClient client = converter.toEntity(form);
        client.setName(form.getName().strip());
        client.setStatus(0);
        client.setRevision(0);
        try {
            clients.insert(client);
        } catch (DuplicateKeyException ex) {
            throw conflict("接入方标识已登记");
        }
        audit(client, "REGISTER", null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeTrust(Long id, AiClientTrustForm form) {
        AiClient client = lockClient(id);
        requireRevision(client.getRevision(), form.getRevision());
        requireTrust(client.getClientId(), form.getTrustRef(), form.getKeyVersion());
        String previous = client.getKeyVersion();
        if (previous.equals(form.getKeyVersion()) && client.getTrustRef().equals(form.getTrustRef())) {
            return;
        }
        client.setTrustRef(form.getTrustRef());
        client.setKeyVersion(form.getKeyVersion());
        client.setRevision(client.getRevision() + 1);
        clients.updateById(client);
        audit(client, "CHANGE_TRUST", null, previous);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, AiClientStatusForm form) {
        AiClient client = lockClient(id);
        requireRevision(client.getRevision(), form.getRevision());
        if (form.getStatus() == 1) {
            requireTrust(client.getClientId(), client.getTrustRef(), client.getKeyVersion());
        }
        if (form.getStatus().equals(client.getStatus())) {
            return;
        }
        client.setStatus(form.getStatus());
        client.setRevision(client.getRevision() + 1);
        clients.updateById(client);
        audit(client, form.getStatus() == 1 ? "ENABLE" : "DISABLE", null, null);
    }

    @Override
    public IPage<AiClientMappingVO> mappings(Long id, AdminPageQuery query) {
        return mappings.mappingPage(new Page<>(query.getPageNum(), query.getPageSize()), getClient(id).getClientId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMapping(Long id, AiClientMappingForm form) {
        AiClient client = lockClient(id);
        requireTarget(form.getTargetTenantId());
        AiClientMapping mapping = converter.toMapping(form, client.getClientId());
        mapping.setStatus(1);
        mapping.setRevision(0);
        try {
            mappings.insert(mapping);
        } catch (DuplicateKeyException ex) {
            throw conflict("映射已存在或外部企业号已有启用的映射，请核对后再操作");
        }
        audit(client, "ADD_MAPPING", mapping, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeMappingStatus(Long id, AiClientStatusForm form) {
        AiClientMapping mapping = mappings.selectOne(new LambdaQueryWrapper<AiClientMapping>()
                .eq(AiClientMapping::getId, id).last("FOR UPDATE"));
        if (mapping == null) {
            throw new BizException(ResultCode.RESOURCE_NOT_FOUND, "映射不存在");
        }
        requireRevision(mapping.getRevision(), form.getRevision());
        if (form.getStatus().equals(mapping.getStatus())) {
            return;
        }
        if (form.getStatus() == 1) {
            requireTarget(mapping.getTargetTenantId());
        }
        AiClient client = requireClient(clients.selectOne(new LambdaQueryWrapper<AiClient>()
                .eq(AiClient::getClientId, mapping.getClientId()).last("FOR UPDATE")));
        mapping.setStatus(form.getStatus());
        mapping.setRevision(mapping.getRevision() + 1);
        try {
            mappings.updateById(mapping);
        } catch (DuplicateKeyException ex) {
            throw conflict("该外部企业号已有启用的映射");
        }
        audit(client, form.getStatus() == 1 ? "ENABLE_MAPPING" : "DISABLE_MAPPING", mapping, null);
    }

    @Override
    public AiClientCheckVO checkMapping(Long id, String externalTenantId) {
        List<ClientBinding> matches = mappings.activeBindings(id, externalTenantId);
        if (matches.size() != 1) {
            throw new BizException(ResultCode.RESOURCE_NOT_FOUND, "未找到唯一有效的企业映射");
        }
        ClientBinding binding = matches.get(0);
        requireTrust(binding.clientId(), binding.trustRef(), binding.keyVersion());
        return new AiClientCheckVO(binding.clientId(), binding.externalTenantId(),
                binding.targetTenantId(), binding.keyVersion());
    }

    @Override
    public IPage<AiClientAuditVO> audits(Long id, AdminPageQuery query) {
        return clients.auditPage(new Page<>(query.getPageNum(), query.getPageSize()), getClient(id).getClientId());
    }

    private AiClient getClient(Long id) {
        return requireClient(clients.selectById(id));
    }

    private AiClient lockClient(Long id) {
        return requireClient(clients.selectOne(new LambdaQueryWrapper<AiClient>()
                .eq(AiClient::getId, id).last("FOR UPDATE")));
    }

    private AiClient requireClient(AiClient client) {
        if (client == null) {
            throw new BizException(ResultCode.RESOURCE_NOT_FOUND, "接入方不存在");
        }
        return client;
    }

    private void requireTarget(Long targetTenantId) {
        try {
            tenants.requireAvailableTenant(targetTenantId);
        } catch (BizException ex) {
            throw new BizException(ResultCode.PARAM_ERROR, "目标企业不可用，请重新选择");
        }
    }

    private void requireTrust(String clientId, String reference, String version) {
        if (!trust.options().contains(new AiClientTrustVO(clientId, reference, version))) {
            throw new BizException(ResultCode.PARAM_ERROR, "信任配置不可用，请核对接入方和公钥版本");
        }
    }

    private void requireRevision(Integer current, Integer requested) {
        if (!current.equals(requested)) {
            throw conflict("记录已变更，请刷新后重试");
        }
    }

    private BizException conflict(String message) {
        return new BizException(ResultCode.DATABASE_PRIMARY_KEY_CONFLICT, message);
    }

    private void audit(AiClient client, String action, AiClientMapping mapping, String previous) {
        if (clients.appendAudit(client, action, mapping, previous,
                UserContext.getUserId(), UserContext.getUsername()) != 1) {
            throw new BizException("接入变更记录写入失败");
        }
    }
}
