package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "可绑定企业")
public record AiClientTargetVO(
        @Schema(description = "目标平台企业ID") Long targetTenantId,
        @Schema(description = "目标企业名称") String targetTenantName) {
}
