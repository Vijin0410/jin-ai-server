package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.RoleDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.common.web.model.Option;
import com.wangjin.ai.system.model.entity.SysRole;
import com.wangjin.ai.system.model.form.RoleForm;
import com.wangjin.ai.system.model.vo.RolePageVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * 角色对象转换器
 */
@Mapper(componentModel = "spring")
public interface RoleConverter {

    Page<RolePageVO> entity2Page(Page<SysRole> page);

    @Mappings({
            @Mapping(target = "value", source = "id"),
            @Mapping(target = "label", source = "name")
    })
    Option<Long> entity2Option(SysRole role);

    List<Option<Long>> entities2Options(List<SysRole> roles);

    SysRole form2Entity(RoleForm roleForm);

    @Mapping(target = "preset",
            expression = "java(com.wangjin.ai.system.constant.RoleCodes.isPreset(entity.getCode()))")
    RoleDetailVO entity2Form(SysRole entity);
}
