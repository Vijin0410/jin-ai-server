package com.wangjin.ai.system.constant;
/** 开发基座预置角色。业务角色由具体项目自行增加。 */
public enum RoleCodes {
    ROOT("ROOT", "系统管理员"), TENANT_ADMIN("TENANT_ADMIN", "租户管理员");
    private final String code;
    private final String label;
    RoleCodes(String code, String label) { this.code = code; this.label = label; }
    public String getCode() { return code; }
    public String getLabel() { return label; }
    public static boolean isPreset(String code) {
        for (RoleCodes role : values()) if (role.code.equalsIgnoreCase(code)) return true;
        return false;
    }
}
