package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "角色表单")
@Data
public class RoleForm {

    @Schema(description = "角色ID")
    @Min(0)
    private Long id;

    @Schema(description = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;

    @Schema(description = "角色编码")
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String code;


    @Schema(description = "排序（升序）")
    @NotNull(message = "排序（升序）不能为空")
    @Min(0)
    private Integer sort;
    @Schema(description = "状态（1启用 0禁用）")
    @NotNull(message = "状态（1启用 0禁用）不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
    @Schema(description = "数据权限范围")
    @NotNull(message = "数据权限范围不能为空")
    @Min(1)
    @Max(5)
    private Integer dataScope;
    @Schema(description = "自定义数据权限部门ID")
    @Size(max = 512, message = "字段长度不能超过512")
    private String deptIds;

    /** 是否系统预置角色（只读回显；预置角色编码不允许修改） */
    @Schema(description = "是否系统预置角色（只读回显）")
    private Boolean preset;
}
