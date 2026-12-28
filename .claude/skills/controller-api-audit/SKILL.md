---
name: controller-api-audit
description: 按请求检查 Java HTTP API 的分层、响应模型、参数校验、鉴权与数据范围，适用于各类 Spring 管理项目。
---

# Controller 审查

从目标 Controller 沿 Service、Mapper、SQL 和前端调用检查真实链路，仅报告可验证问题。

- 每个非匿名方法有 @PreAuthorize，匿名白名单与业务理由一致；检查 JWT authority 与菜单种子对应。
- Controller 不直接依赖 Mapper，写入 @Valid，分页限额；响应不泄漏 Entity、Form、密码或密钥。
- 资源路径遵守 AGENTS.md；详情、新增、更新、删除与前端路径一致。
- 按 ID 读取/修改必须验证所属范围；查询过滤不能被客户端辅助字段绕过；跨租户入口只允许平台权限。
- 事务、唯一约束、缓存失效与失败分支一致；明确 PUT 全量与 PATCH 三态差异。
- 按严重性说明触发条件、代码位置和修复方向，避免只因风格差异要求重构。
