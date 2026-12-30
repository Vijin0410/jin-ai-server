package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "切换信任配置")
public class AiClientTrustForm {

    @Schema(description = "变更版本号")
    @NotNull(message = "变更版本号不能为空")
    @Min(value = 0, message = "变更版本号不能为负数")
    private Integer revision;

    @Schema(description = "部署环境中的信任配置别名")
    @NotBlank(message = "请选择信任配置")
    @Pattern(regexp = "^[a-z][a-z0-9_-]{0,63}$", message = "信任配置别名格式不正确")
    private String trustRef;

    @Schema(description = "登记的公钥版本")
    @NotBlank(message = "请选择公钥版本")
    @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_.-]{0,31}$", message = "公钥版本格式不正确")
    private String keyVersion;
}
