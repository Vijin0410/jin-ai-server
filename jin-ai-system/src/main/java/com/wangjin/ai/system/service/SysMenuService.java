package com.wangjin.ai.system.service;

import com.wangjin.ai.system.model.vo.MenuDetailVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wangjin.common.web.model.Option;
import com.wangjin.ai.system.model.entity.SysMenu;
import com.wangjin.ai.system.model.form.MenuForm;
import com.wangjin.ai.system.model.query.MenuQuery;
import com.wangjin.ai.system.model.vo.MenuVO;
import com.wangjin.ai.system.model.vo.RouteVO;

import java.util.List;
import java.util.Set;

public interface SysMenuService extends IService<SysMenu> {

    List<MenuVO> listMenus(MenuQuery queryParams);

    List<Option<Long>> listMenuOptions(String menuType);

    List<RouteVO> listRoutes();

    MenuDetailVO getMenuForm(Long id);

    boolean saveMenu(MenuForm form);

    void deleteMenu(List<Long> ids);

    Set<String> listRolePerms(Set<String> roles);

    Set<String> listClientPerms(Long userId);
}
