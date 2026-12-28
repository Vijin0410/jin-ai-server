package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "字典类型表单")
@Data
public class DictTypeForm {

    @Schema(description = "字典类型ID")
    @Min(0)
    private Long id;
    @Schema(description = "字典类型名称")
    @NotBlank(message = "字典类型名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;
    @Schema(description = "字典类型编码")
    @NotBlank(message = "字典类型编码不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String code;
    @Schema(description = "状态（1启用 0禁用）")
    @Min(0)
    @Max(1)
    private Integer status;
    @Schema(description = "备注")
    @Size(max = 255, message = "字段长度不能超过255")
    private String remark;
    @Schema(description = "分组编码")
    @Size(max = 64, message = "字段长度不能超过64")
    private String groupCode;
}
