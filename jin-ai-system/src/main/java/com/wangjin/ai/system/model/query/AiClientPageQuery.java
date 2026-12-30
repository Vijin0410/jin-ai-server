package com.wangjin.ai.system.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "接入方分页查询")
public class AiClientPageQuery extends AdminPageQuery {

    @Schema(description = "接入方名称或标识")
    @Size(max = 64, message = "搜索词最多64个字符")
    private String keywords;

    @Schema(description = "接入方状态（1启用 0停用）")
    @Min(value = 0, message = "状态只能为0或1")
    @Max(value = 1, message = "状态只能为0或1")
    private Integer status;
}
