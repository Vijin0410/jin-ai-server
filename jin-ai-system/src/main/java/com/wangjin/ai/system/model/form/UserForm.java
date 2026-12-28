package com.wangjin.ai.system.model.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "用户表单")
@Data
public class UserForm {

    @Schema(description = "用户ID")
    @Min(0)
    private Long id;

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名最多64字")
    private String username;

    @Schema(description = "昵称")
    @NotBlank(message = "昵称不能为空")
    @Size(max = 64, message = "昵称最多64字")
    private String nickname;

    @Schema(description = "手机号")
    @Pattern(regexp = "^(1[3-9]\\d{9})?$", message = "手机号格式不正确")
    @Size(max = 64, message = "字段长度不能超过64")
    private String phone;
    @Schema(description = "性别（字典 gender）")
    @Min(0) @Max(2)
    @NotNull(message = "性别（字典 gender）不能为空")
    private Integer gender;
    @Schema(description = "头像（对象键）")
    @Size(max = 255, message = "字段长度不能超过255")
    private String avatar;
    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "字段长度不能超过128")
    private String email;
    @Schema(description = "状态（1启用 0禁用）")
    @Min(0) @Max(1)
    @NotNull(message = "状态（1启用 0禁用）不能为空")
    private Integer status;

    /** 所属部门（可选；部门为租户内可选组织维度，用户可不绑定部门） */
    @Schema(description = "所属部门ID（可选）")
    @Min(0)
    private Long deptId;

    @Schema(description = "角色ID集合")
    @NotEmpty(message = "用户角色不能为空")
    private List<Long> roleIds;

}
