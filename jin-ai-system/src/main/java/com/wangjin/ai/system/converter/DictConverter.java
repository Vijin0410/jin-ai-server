package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.DictDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.entity.SysDict;
import com.wangjin.ai.system.model.form.DictForm;
import com.wangjin.ai.system.model.vo.DictPageVO;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;

/**
 * 字典数据项对象转换器
 */
@Mapper(componentModel = "spring")
public interface DictConverter {

    Page<DictPageVO> entity2Page(Page<SysDict> page);

    DictDetailVO entity2Form(SysDict entity);

    @InheritInverseConfiguration(name = "entity2Form")
    SysDict form2Entity(DictForm form);
}
