package com.wangjin.ai.system.constant;
import com.wangjin.ai.system.model.entity.SysMenu;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
/** 按权限与父链解析授权，避免写死菜单 ID。租户管理员不具有平台管理、全局菜单和字典维护权限。 */
public final class PresetRoleMenus {
    private PresetRoleMenus() { }
    public static List<Long> resolve(RoleCodes role, List<SysMenu> menus) {
        if (role == RoleCodes.ROOT) return menus.stream().map(SysMenu::getId).toList();
        Set<Long> ids = new HashSet<>();
        menus.stream().filter(m -> m.getPerm() != null &&
                (m.getPerm().startsWith("system:user:") || m.getPerm().startsWith("system:role:")
                || m.getPerm().startsWith("system:dept:"))).forEach(m -> ids.add(m.getId()));
        boolean changed;
        do {
            changed = false;
            for (SysMenu menu : menus) if (ids.contains(menu.getId()) && menu.getParentId() != null
                    && menu.getParentId() != 0) changed |= ids.add(menu.getParentId());
        } while (changed);
        return ids.stream().toList();
    }
}
