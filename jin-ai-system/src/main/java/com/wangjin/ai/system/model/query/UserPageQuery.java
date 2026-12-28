package com.wangjin.ai.system.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户分页查询")
public class UserPageQuery extends AdminPageQuery {

    @Schema(description = "关键字（用户名/昵称/手机号）")
    private String keywords;
    @Schema(description = "状态（1启用 0禁用）")
    private Integer status;
    @Schema(description = "部门ID")
    private Long deptId;
    @Schema(description = "租户ID（ROOT 跨租户筛选用，非 ROOT 忽略）")
    private Long tenantId;
}
