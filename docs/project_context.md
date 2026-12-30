# 动态开发上下文

最近更新于 2026-12-30。管理端采用租户模板，Gateway、Admin、Runtime 分别独立启动。

- 认证 /auth/login、/auth/me、/auth/change-password；仅登录公开，平台固定提交 default，企业手填编码。改密前仅允许必要操作。
- 用户 /api/v1/users，角色 /api/v1/roles，菜单 /api/v1/menus，部门 /api/v1/dept，字典 /api/v1/dict（类型 /types）。
- 列表 /page，回显 /{id}/form（返回 DetailVO），新增 /add，修改 /{id}/update，删除 /delete?ids=。
- 权限 system:资源:list/view/add/edit/delete；用户另有 password/status，角色 assign/status。菜单为全局维护，字典沿用 ROOT 维护。
- 文件 /api/v1/files（仅 MINIO_ENABLED=true 时装配），前端复用 fileApi 与用户头像上传。
- 复用 SystemCacheService、各 MapStruct Converter、Input clearable、Table、Pagination、ConfirmDialog。
- 租户 /api/v1/tenants；已取消匿名下拉，登录后按权限查询 /options；开通仅初始化 TENANT_ADMIN 与 admin，不创建业务数据。PresetRoleMenus 按权限和祖先菜单授权。
- 当前存量 PUT 提交完整表单；可清空字段使用 ALWAYS，不能直接作为纯 PATCH 范本。新增部分更新先按 AGENTS.md 引入 JsonNullable。
- 平台管理员显式选择管理范围，普通管理员无权跨租户。匿名访问受保护 API 返回 401，方法权限或越权切换被拒绝时返回 403 和 A0301。
- ConsoleRoutes 处理前端深链接。网关只转发 /auth/**、/api/v1/** 和 GET /runtime/health。运行服务仅暴露健康检查，未创建 ChatModel、EmbeddingModel 或 ChatClient。
- 默认直连，启用 nacos profile 后按服务名寻址。三个服务向 jin-ai-dev / JIN_AI 注册，见[部署手册](deployment/nacos-deployment.md)。
- 本机共享 PostgreSQL 5432 的 jin_ai_admin 库、Redis 6379 的 DB 2 和 MinIO 9000 的 jin-ai-server 私有桶。凭据只在本机环境或部署环境中注入。
- 新的 AI 业务 API 需显式规划路由和鉴权，详见 [需求计划](implementation-plan.md)。

## 接入系统

页面 `/system/clients` 属于平台管理，接口前缀为 `/api/v1/ai/clients`。仅平台登录账号可用，逐方法核验 `ai:client:` 下的权限。顶部组织选择与登录平台身份分开，映射目标由具备映射权限的管理员显式选择。记录 ID 和目标企业 ID 按字符串传输。

| 方法及相对路径 | 输入与成功载荷 | 权限后缀 |
|---|---|---|
| GET `/page` | 可选 keywords、status，返回接入方分页，含状态、信任配置可用性和公钥版本 | list |
| GET `/trust/options` | 返回部署清单中的接入方标识、公开别名和公钥版本 | add 或 edit |
| POST `/add` | clientId、name、trustRef、keyVersion，登记为停用 | add |
| PUT `/{id}/trust` | revision、trustRef、keyVersion，切换至该接入方的已配版本 | edit |
| PUT `/{id}/status` | revision、status（1 启用，0 停用） | status |
| GET `/targets/options` | 返回可用企业的 ID 与名称 | map |
| GET `/{id}/mappings/page` | 返回该接入方的外部企业号、目标企业与映射状态 | list |
| POST `/{id}/mappings/add` | externalTenantId、targetTenantId，新增启用的映射 | map |
| PUT `/mappings/{id}/status` | 映射记录的 revision、status | map |
| GET `/{id}/mappings/check` | 按 externalTenantId 校验当前映射，返回有效的目标企业和公钥版本 | list |
| GET `/{id}/audits/page` | 按最新变更在前列出动作、操作人、时间、企业和版本 | audit |

分页统一使用 pageNum、pageSize（最多 200），写入成功返回 `00000`。未登录为 HTTP 401，非平台身份或缺少按钮权限为 403 / A0301。业务拒绝为 HTTP 400，参数或信任配置无效用 A0400，记录缺失或无法解析有效映射用 A0401，重复登记、映射冲突或并发版本过期用 C0341。状态与信任是独立的必填操作。
