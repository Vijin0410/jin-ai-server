package com.wangjin.ai.system.model.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Data
@Schema(description = "租户表单")
public class TenantForm {

    @Schema(description = "租户ID")
    @Min(0)
    private Long id;

    @Schema(description = "租户名称")
    @NotBlank(message = "租户名称不能为空")
    @Size(max = 64, message = "字段长度不能超过64")
    private String name;

    @Schema(description = "企业编码，default 为平台保留编码")
    @NotBlank(message = "企业编码不能为空")
    @Size(max = 64, message = "企业编码最多64字")
    private String code;

    public void setCode(String code) {
        this.code = code == null ? null : code.strip();
    }

    @Schema(description = "状态（1启用 0禁用）")
    @NotNull(message = "状态（1启用 0禁用）不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
    @Schema(description = "联系人")
    @Size(max = 64, message = "字段长度不能超过64")
    private String contact;
    @Schema(description = "联系电话")
    @Size(max = 64, message = "字段长度不能超过64")
    @Pattern(regexp = "^(1[3-9]\\d{9})?$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @Schema(description = "备注")
    @Size(max = 255, message = "字段长度不能超过255")
    private String remark;

    /** 开通时管理员登录名；空则默认 admin */
    @Schema(description = "管理员用户名（仅新增）")
    @Size(max = 64, message = "字段长度不能超过64")
    private String adminUsername;

    /** 开通时管理员昵称；空则用联系人或租户名 */
    @Schema(description = "管理员昵称（仅新增）")
    @Size(max = 64, message = "字段长度不能超过64")
    private String adminNickname;

    /** 开通时管理员初始密码；空则用系统默认密码 */
    @Schema(description = "管理员初始密码（仅新增，不回显）")
    @Size(max = 4000, message = "字段长度不能超过4000")
    private String adminPassword;



    /** 开通时同步的字典类型编码（仅新增；从默认租户复制勾选类型的字典值；空则不同步字典） */
    @Schema(description = "开通时同步的字典类型编码（仅新增；从默认租户复制勾选类型，空则不同步字典）")
    private java.util.List<String> syncDictTypes;
}
