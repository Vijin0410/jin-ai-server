package com.wangjin.ai.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.entity.AiClient;
import com.wangjin.ai.system.model.entity.AiClientMapping;
import com.wangjin.ai.system.model.vo.AiClientAuditVO;
import com.wangjin.ai.system.model.vo.AiClientTargetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiClientMapper extends BaseMapper<AiClient> {

    List<AiClientTargetVO> listTargets();

    int appendAudit(@Param("client") AiClient client, @Param("action") String action,
                    @Param("mapping") AiClientMapping mapping, @Param("previousVersion") String previousVersion,
                    @Param("operatorId") Long operatorId, @Param("operatorName") String operatorName);

    Page<AiClientAuditVO> auditPage(Page<AiClientAuditVO> page, @Param("clientId") String clientId);
}
