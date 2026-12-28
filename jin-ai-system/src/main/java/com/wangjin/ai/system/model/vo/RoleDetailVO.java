package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "角色表单")
@Data
public class RoleDetailVO {

    @Schema(description = "角色ID")
    private Long id;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色编码")
    private String code;


    @Schema(description = "排序（升序）")
    private Integer sort;
    @Schema(description = "状态（1启用 0禁用）")
    private Integer status;
    @Schema(description = "数据权限范围")
    private Integer dataScope;
    @Schema(description = "自定义数据权限部门ID")
    private String deptIds;

    /** 是否系统预置角色（只读回显；预置角色编码不允许修改） */
    @Schema(description = "是否系统预置角色（只读回显）")
    private Boolean preset;
}
