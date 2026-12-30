package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "新增企业映射")
public class AiClientMappingForm {

    @Schema(description = "外部企业号")
    @NotBlank(message = "外部企业号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_.-]{0,63}$", message = "外部企业号须以字母或数字开头，最多64位，可含点、短横线和下划线")
    private String externalTenantId;

    @Schema(description = "目标平台企业ID")
    @NotNull(message = "请选择目标企业")
    @Min(value = 2, message = "请选择目标企业")
    private Long targetTenantId;
}
