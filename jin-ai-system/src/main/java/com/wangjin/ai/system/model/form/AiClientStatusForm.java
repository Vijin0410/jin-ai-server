package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "启停接入方或映射")
public class AiClientStatusForm {

    @Schema(description = "变更版本号")
    @NotNull(message = "变更版本号不能为空")
    @Min(value = 0, message = "变更版本号不能为负数")
    private Integer revision;

    @Schema(description = "状态（1启用 0停用）")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能为0或1")
    @Max(value = 1, message = "状态只能为0或1")
    private Integer status;
}
