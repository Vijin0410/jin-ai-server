package com.wangjin.ai.system.service;

import com.wangjin.ai.system.model.vo.RoleDetailVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wangjin.common.web.model.Option;
import com.wangjin.ai.system.model.entity.SysRole;
import com.wangjin.ai.system.model.form.RoleForm;
import com.wangjin.ai.system.model.query.RolePageQuery;
import com.wangjin.ai.system.model.vo.RolePageVO;

import java.util.List;
import java.util.Set;

public interface SysRoleService extends IService<SysRole> {

    Page<RolePageVO> getRolePage(RolePageQuery queryParams);

    List<Option<Long>> listRoleOptions();

    boolean saveRole(RoleForm form);

    RoleDetailVO getRoleForm(Long roleId);

    boolean updateRoleStatus(Long roleId, Integer status);

    boolean deleteRoles(String ids);

    List<Long> getRoleMenuIds(Long roleId, Integer type);

    boolean updateRoleMenus(Long roleId, Integer type, List<Long> menuIds);

    Integer getMaxDataRangeDataScope(Set<String> roles);
}
