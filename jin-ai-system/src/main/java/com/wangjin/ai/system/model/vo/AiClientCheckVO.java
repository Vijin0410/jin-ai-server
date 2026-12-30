package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "当前有效的映射")
public record AiClientCheckVO(
        @Schema(description = "接入方标识") String clientId,
        @Schema(description = "外部企业号") String externalTenantId,
        @Schema(description = "目标平台企业ID") Long targetTenantId,
        @Schema(description = "登记的公钥版本") String keyVersion) {
}
