package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "可选的公开信任配置")
public record AiClientTrustVO(
        @Schema(description = "接入方标识") String clientId,
        @Schema(description = "部署环境中的信任配置别名") String trustRef,
        @Schema(description = "登记的公钥版本") String keyVersion) {
}
