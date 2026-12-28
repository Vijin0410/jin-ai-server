package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.TenantDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.entity.SysTenant;
import com.wangjin.ai.system.model.form.TenantForm;
import com.wangjin.ai.system.model.vo.TenantPageVO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 租户对象转换器
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TenantConverter {

    Page<TenantPageVO> entity2Page(Page<SysTenant> page);

    TenantDetailVO entity2Form(SysTenant entity);

    @BeanMapping(ignoreUnmappedSourceProperties = {"adminUsername", "adminNickname", "adminPassword"})
    @Mapping(target = "id", ignore = true)
    SysTenant form2Entity(TenantForm form);
}
