package com.wangjin.ai.system.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.wangjin.common.base.BaseTenantEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_client")
@Schema(description = "平台接入方")
public class AiClient extends BaseTenantEntity<Long> {

    /** 接入方标识 */
    private String clientId;

    /** 接入方名称 */
    private String name;

    /** 部署环境中的信任配置别名 */
    private String trustRef;

    /** 登记的公钥版本 */
    private String keyVersion;

    /** 接入方状态（1启用 0停用） */
    private Integer status;

    /** 变更版本号 */
    private Integer revision;
}
