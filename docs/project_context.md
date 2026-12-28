# 动态开发上下文

最近更新于 2026-12-28。管理端采用租户模板，Gateway、Admin、Runtime 分别独立启动。

- 认证 /auth/login、/auth/me、/auth/change-password；登录和租户下拉公开，改密前仅允许必要操作。
- 用户 /api/v1/users，角色 /api/v1/roles，菜单 /api/v1/menus，部门 /api/v1/dept，字典 /api/v1/dict（类型 /types）。
- 列表 /page，回显 /{id}/form（返回 DetailVO），新增 /add，修改 /{id}/update，删除 /delete?ids=。
- 权限 system:资源:list/view/add/edit/delete；用户另有 password/status，角色 assign/status。菜单为全局维护，字典沿用 ROOT 维护。
- 文件 /api/v1/files（仅 MINIO_ENABLED=true 时装配），前端复用 fileApi 与用户头像上传。
- 复用 SystemCacheService、各 MapStruct Converter、Input clearable、Table、Pagination、ConfirmDialog。
- 租户 /api/v1/tenants；公开 /options-public；开通仅初始化 TENANT_ADMIN 与 admin，不创建业务数据。PresetRoleMenus 按权限和祖先菜单授权。
- 当前存量 PUT 提交完整表单；可清空字段使用 ALWAYS，不能直接作为纯 PATCH 范本。新增部分更新先按 AGENTS.md 引入 JsonNullable。
- 平台管理员显式选择管理范围，普通管理员无权跨租户。匿名访问受保护 API 返回 401，方法权限或越权切换被拒绝时返回 403 和 A0301。
- ConsoleRoutes 处理前端深链接。网关只转发 /auth/**、/api/v1/** 和 GET /runtime/health。运行服务仅暴露健康检查，未创建 ChatModel、EmbeddingModel 或 ChatClient。
- 新的 AI 业务 API 需显式规划路由和鉴权，详见 [需求计划](implementation-plan.md)。
