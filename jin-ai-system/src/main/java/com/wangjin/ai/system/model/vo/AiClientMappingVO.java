package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "企业映射记录")
public class AiClientMappingVO {

    @Schema(description = "映射记录ID")
    private Long id;

    @Schema(description = "外部企业号")
    private String externalTenantId;

    @Schema(description = "目标平台企业ID")
    private Long targetTenantId;

    @Schema(description = "目标企业名称")
    private String targetTenantName;

    @Schema(description = "映射状态（1启用 0停用）")
    private Integer status;

    @Schema(description = "变更版本号")
    private Integer revision;
}
