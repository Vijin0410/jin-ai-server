package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户表单")
@Data
public class UserDetailVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;
    @Schema(description = "性别（字典 gender）")
    private Integer gender;
    @Schema(description = "头像（对象键）")
    private String avatar;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "状态（1启用 0禁用）")
    private Integer status;

    /** 所属部门（可选；部门为租户内可选组织维度，用户可不绑定部门） */
    @Schema(description = "所属部门ID（可选）")
    private Long deptId;

    @Schema(description = "角色ID集合")
    private List<Long> roleIds;

}
