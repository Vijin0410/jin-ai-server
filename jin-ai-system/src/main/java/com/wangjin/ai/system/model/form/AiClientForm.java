package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "登记接入方")
public class AiClientForm {

    @Schema(description = "接入方标识")
    @NotBlank(message = "请选择接入方标识")
    @Pattern(regexp = "^[a-z][a-z0-9_-]{0,63}$", message = "接入方标识格式不正确")
    private String clientId;

    @Schema(description = "接入方名称")
    @NotBlank(message = "接入方名称不能为空")
    @Size(max = 64, message = "接入方名称最多64个字符")
    private String name;

    @Schema(description = "部署环境中的信任配置别名")
    @NotBlank(message = "请选择信任配置")
    @Pattern(regexp = "^[a-z][a-z0-9_-]{0,63}$", message = "信任配置别名格式不正确")
    private String trustRef;

    @Schema(description = "登记的公钥版本")
    @NotBlank(message = "请选择公钥版本")
    @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_.-]{0,31}$", message = "公钥版本格式不正确")
    private String keyVersion;
}
