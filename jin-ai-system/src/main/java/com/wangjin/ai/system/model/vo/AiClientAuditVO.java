package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "接入变更记录")
public class AiClientAuditVO {

    @Schema(description = "审计记录ID")
    private Long id;

    @Schema(description = "变更动作")
    private String action;

    @Schema(description = "外部企业号")
    private String externalTenantId;

    @Schema(description = "目标平台企业ID")
    private Long targetTenantId;

    @Schema(description = "变更前公钥版本")
    private String previousVersion;

    @Schema(description = "操作时登记的公钥版本")
    private String keyVersion;

    @Schema(description = "操作人ID")
    private Long operatorId;

    @Schema(description = "操作人账号")
    private String operatorName;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;
}
