package com.wangjin.ai.system.converter;

import com.wangjin.ai.system.model.vo.UserDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wangjin.ai.system.model.bo.UserBO;
import com.wangjin.ai.system.model.entity.SysUser;
import com.wangjin.ai.system.model.form.UserForm;
import com.wangjin.ai.system.model.vo.UserInfoVO;
import com.wangjin.ai.system.model.vo.UserPageVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 用户对象转换器
 */
@Mapper(componentModel = "spring")
public interface UserConverter {

    UserPageVO bo2Vo(UserBO bo);

    Page<UserPageVO> bo2Vo(Page<UserBO> bo);

    UserDetailVO entity2Form(SysUser entity);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "lastPasswordChangeTime", ignore = true)
    SysUser form2Entity(UserForm form);

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "perms", ignore = true)
    @Mapping(target = "pwdResetRequired", ignore = true)
    UserInfoVO entity2UserInfoVo(SysUser entity);
}
