package com.wangjin.ai.auth.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录入参。
 */
@Data
@Schema(description = "平台与企业登录表单")
public class LoginForm {

    @Schema(description = "用户名")
    @NotBlank(message = "请输入用户名")
    private String username;

    @Schema(description = "密码")
    @NotBlank(message = "请输入密码")
    private String password;

    @Schema(description = "企业编码。平台登录传 default，兼容旧客户端省略此字段", maxLength = 64)
    @Size(min = 1, message = "请输入企业编码")
    @Size(max = 64, message = "企业编码不能超过 64 个字符")
    private String tenantCode;

    public void setTenantCode(String tenantCode) {
        this.tenantCode = tenantCode == null ? null : tenantCode.strip();
    }
}
