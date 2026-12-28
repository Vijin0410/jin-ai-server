package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "部门表单")
@Data
public class DeptForm {

    @Schema(description = "部门ID")
    @Min(0)
    private Long id;

    @Schema(description = "部门名称")
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;

    @Schema(description = "父部门ID")
    @NotNull(message = "父部门ID不能为空")
    @Min(0)
    private Long parentId;

    @Schema(description = "状态（1启用 0禁用）")
    @NotNull(message = "状态（1启用 0禁用）不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
    @Schema(description = "排序（升序）")
    @NotNull(message = "排序（升序）不能为空")
    @Min(0)
    private Integer sort;
    @Schema(description = "负责人ID")
    @Min(0)
    private Long leaderId;
}
