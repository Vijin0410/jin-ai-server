package com.wangjin.ai.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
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

import java.util.List;

public interface AiClientService {

    IPage<AiClientVO> page(AiClientPageQuery query);

    List<AiClientTrustVO> trustOptions();

    List<AiClientTargetVO> targets();

    void register(AiClientForm form);

    void changeTrust(Long id, AiClientTrustForm form);

    void changeStatus(Long id, AiClientStatusForm form);

    IPage<AiClientMappingVO> mappings(Long id, AdminPageQuery query);

    void addMapping(Long id, AiClientMappingForm form);

    void changeMappingStatus(Long id, AiClientStatusForm form);

    AiClientCheckVO checkMapping(Long id, String externalTenantId);

    IPage<AiClientAuditVO> audits(Long id, AdminPageQuery query);
}
