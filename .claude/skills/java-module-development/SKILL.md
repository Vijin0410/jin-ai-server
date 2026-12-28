---
name: java-module-development
description: 在基于 wj-framework 的 Java 管理服务中开发模块、CRUD、权限与数据库迁移，不包含行业业务规则。
---

# Java 模块开发

先读根 AGENTS.md；接口新增或变更时查 docs/project_context.md，确认可复用 Service 和权限。

1. 在 jin-ai-system 或 jin-ai-auth 对应模块下按 controller/service/service.impl/mapper/model/converter 分层，禁止功能名与层级套娃。Controller 只调 Service。
2. 请求 Form + @Valid，复杂查询 Query，响应 VO；详情也用 VO。字段写中文 Schema/Javadoc，与 PostgreSQL COMMENT 保持含义一致。
3. 先明确必填、长度、格式、可清空与跨字段约束，再同步 jakarta validation 和前端 zod；转换用 MapStruct。
4. 更新契约必须明确。已有完整表单 PUT 不等于严格三态 PATCH；新建部分更新先引入 JsonNullable 与 Jackson 模块，按字段存在性更新，不给所有字段盲目 ALWAYS。
5. 接口加 OpenAPI 与 @PreAuthorize；权限来自 sys_menu.perm 写入 JWT。补齐菜单种子与角色默认授权，重新登录验证权限。
6. 多表写事务 rollbackFor=Exception；字典、用户和部门修改沿用缓存刷新。复杂 SQL 放 XML，使用参数绑定，分页限制上限。
7. 租户业务表继承 BaseTenantEntity，防客户端覆盖作用域。数据范围 Mapper 使用 @DataPermission。
8. 新 DDL/索引/注释汇总 schema.sql，种子汇总 data.sql，运行 python scripts/sync_init_data.py 与 --check；存量库另加迁移，不修改已部署历史。
9. 执行 mvn package；核心权限或事务变更用隔离数据库测试，禁止对已有项目库执行开发初始化。
