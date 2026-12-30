package com.wangjin.ai.system.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.wangjin.common.base.BaseTenantEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_client_mapping")
@Schema(description = "接入方企业映射")
public class AiClientMapping extends BaseTenantEntity<Long> {

    /** 接入方标识 */
    private String clientId;

    /** 外部企业号 */
    private String externalTenantId;

    /** 目标平台企业ID */
    private Long targetTenantId;

    /** 映射状态（1启用 0停用） */
    private Integer status;

    /** 变更版本号 */
    private Integer revision;
}
