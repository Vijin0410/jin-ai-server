package com.wangjin.ai.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "接入方列表记录")
public class AiClientVO {

    @Schema(description = "接入方记录ID")
    private Long id;

    @Schema(description = "接入方标识")
    private String clientId;

    @Schema(description = "接入方名称")
    private String name;

    @Schema(description = "登记的公钥版本")
    private String keyVersion;

    @Schema(description = "接入方状态（1启用 0停用）")
    private Integer status;

    @Schema(description = "变更版本号")
    private Integer revision;

    @Schema(description = "登记的信任配置与当前部署版本是否匹配")
    private Boolean trustAvailable;
}
