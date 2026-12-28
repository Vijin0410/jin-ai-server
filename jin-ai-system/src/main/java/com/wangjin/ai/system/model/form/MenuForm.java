package com.wangjin.ai.system.model.form;

import com.wangjin.common.enums.MenuTypeEnum;
import com.wangjin.ai.system.model.vo.Meta;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "菜单表单")
@Data
public class MenuForm {

    @Schema(description = "菜单ID")
    @Min(0)
    private Long id;
    @Schema(description = "父菜单ID")
    @Min(0)
    private Long parentId;
    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;
    @Schema(description = "菜单类型")
    @NotNull(message = "菜单类型不能为空")
    private MenuTypeEnum type;
    @Schema(description = "路由路径")
    @Size(max = 128, message = "字段长度不能超过128")
    private String path;
    @Schema(description = "前端组件")
    @Size(max = 128, message = "字段长度不能超过128")
    private String component;
    @Schema(description = "重定向地址")
    @Size(max = 128, message = "字段长度不能超过128")
    private String redirect;
    @Schema(description = "路由 meta 信息")
    @NotNull(message = "路由 meta 信息不能为空")
    private Meta meta;
    @Schema(description = "权限标识")
    @Size(max = 128, message = "字段长度不能超过128")
    private String perm;
    @Schema(description = "接口路径")
    @Size(max = 255, message = "字段长度不能超过255")
    private String apiPath;
    @Schema(description = "备注")
    @Size(max = 255, message = "字段长度不能超过255")
    private String remark;
}
