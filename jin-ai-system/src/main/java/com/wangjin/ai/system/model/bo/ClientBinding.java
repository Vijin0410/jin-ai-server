package com.wangjin.ai.system.model.bo;

/** 管理服务内部核验所需的映射快照，信任引用不进入校验响应。 */
public record ClientBinding(String clientId, String externalTenantId, Long targetTenantId,
                            String trustRef, String keyVersion) {
}
