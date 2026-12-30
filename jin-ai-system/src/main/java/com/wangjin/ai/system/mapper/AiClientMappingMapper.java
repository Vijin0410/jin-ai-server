package com.wangjin.ai.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.entity.AiClientMapping;
import com.wangjin.ai.system.model.bo.ClientBinding;
import com.wangjin.ai.system.model.vo.AiClientMappingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiClientMappingMapper extends BaseMapper<AiClientMapping> {

    Page<AiClientMappingVO> mappingPage(Page<AiClientMappingVO> page, @Param("clientId") String clientId);

    List<ClientBinding> activeBindings(@Param("id") Long id, @Param("externalTenantId") String externalTenantId);
}
