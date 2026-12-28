# 2026 年验收摘要

## 2026-12-28 · P0 多租户微服务骨架

- 使用租户模板初始化独立本地仓库，网关托管 React，管理服务复用 auth 与 system，运行服务只加载 Spring AI 依赖和 Actuator。未接入任何真实模型、RAG 或理发店业务库。
- 在 Windows、JDK 17.0.14、Maven 3.6.3、Node 22.18.0 上完成 `mvn clean verify -Pweb`。4 项测试通过，覆盖 403、运行服务无数据源和模型 Bean、网关路由与页面回退。前端 npm ci、TypeScript、Vite 和 ESLint 通过。保留模板已有的 MapStruct 未映射字段提示与关联表复合主键警告。
- 使用独立 PostgreSQL 18.4 与 Redis 5.0.14.1 进程完成 SQL 初始化。Chrome 实测登录、首次改密、进入工作台、刷新租户管理页。临时库开通第二租户，普通账号越权切换及查询平台租户均返回 403/A0301。AI 服务停止期间管理端仍能登录并读取用户、角色、菜单、租户、字典和部门。临时库已清理。
- 新开发库只有平台租户和初始管理员。停启依赖与三个 JAR 后健康检查均为 UP，登录指示首次改密。网关访问 /login 和 /system/tenants 返回 200，/api/unknown 返回 404，未登录 /auth/me 返回 401，/runtime/health 返回 UP。管理服务 /doc.html 与 /v3/api-docs 可访问。
- Compose 配置检查通过，因 Docker Hub 拉取超时，容器版 PostgreSQL 18 与 Redis 7 尚未完成启动验证。上述结果仅覆盖本机开发环境。
