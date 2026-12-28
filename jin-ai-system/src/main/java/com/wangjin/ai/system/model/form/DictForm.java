package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "字典项表单")
@Data
public class DictForm {

    @Schema(description = "字典项ID")
    @Min(0)
    private Long id;
    @Schema(description = "所属字典类型编码")
    @NotBlank(message = "所属字典类型编码不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String typeCode;
    @Schema(description = "字典项名称")
    @NotBlank(message = "字典项名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;
    @Schema(description = "字典项值")
    @NotBlank(message = "字典项值不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String value;
    @Schema(description = "状态（1启用 0禁用）")
    @Min(0)
    @Max(1)
    private Integer status;
    @Schema(description = "排序（升序）")
    @Min(0)
    private Integer sort;
    @Schema(description = "备注")
    @Size(max = 255, message = "字段长度不能超过255")
    private String remark;
}
