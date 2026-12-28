package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.MenuDetailVO;
import com.wangjin.ai.system.model.entity.SysMenu;
import com.wangjin.ai.system.model.form.MenuForm;
import com.wangjin.ai.system.model.vo.MenuVO;
import org.mapstruct.Mapper;

/**
 * 菜单对象转换器
 */
@Mapper(componentModel = "spring")
public interface MenuConverter {

    MenuVO entity2Vo(SysMenu entity);

    MenuDetailVO entity2Form(SysMenu entity);

    SysMenu form2Entity(MenuForm menuForm);
}
