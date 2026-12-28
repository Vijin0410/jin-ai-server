package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.DictTypeDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.entity.SysDictType;
import com.wangjin.ai.system.model.form.DictTypeForm;
import com.wangjin.ai.system.model.vo.DictTypePageVO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 字典类型对象转换器
 */
@Mapper(componentModel = "spring")
public interface DictTypeConverter {

    Page<DictTypePageVO> entity2Page(Page<SysDictType> page);

    DictTypeDetailVO entity2Form(SysDictType entity);

    SysDictType form2Entity(DictTypeForm form);

    List<DictTypeForm> entity2Form(List<SysDictType> entity);

    List<DictTypePageVO> entity2List(List<SysDictType> entities);
}
