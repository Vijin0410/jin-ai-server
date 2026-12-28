package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.DeptDetailVO;
import com.wangjin.ai.system.model.entity.SysDept;
import com.wangjin.ai.system.model.form.DeptForm;
import com.wangjin.ai.system.model.vo.DeptVO;
import org.mapstruct.Mapper;

/**
 * 部门对象转换器
 */
@Mapper(componentModel = "spring")
public interface DeptConverter {

    DeptDetailVO entity2Form(SysDept entity);

    DeptVO entity2Vo(SysDept entity);

    SysDept form2Entity(DeptForm deptForm);
}
