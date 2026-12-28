# Jin AI 管理控制台

前端来自多租户管理模板。提供租户登录、首次改密，以及租户、菜单、用户、角色、部门、字典管理。首页根据登录账号的权限展示入口，当前版本没有模型调用、知识库或问答页面。

## 本地开发

先按 [项目说明](../README.md) 启动网关和管理服务。使用 Node.js 22.12 及以上的 22.x 版本，在本目录运行下面的命令。

```powershell
npm.cmd ci
npm.cmd run dev
```

浏览器打开 [登录页](http://127.0.0.1:5175/login)，首次使用选择平台租户，输入部署时设置的管理员账号和密码。完成首次改密后，平台管理员可直接管理租户和菜单。管理用户、角色、部门和字典前先在顶部选中目标租户。

- 默认配置已可用。需要调整网关地址时执行 `Copy-Item .env.example .env.local`，修改 `VITE_API_PROXY_TARGET`，然后重新启动 Vite。
- 开发时 Vite 将 `/auth/**` 和 `/api/**` 原路径转发到 `http://127.0.0.1:8090`。默认 `VITE_API_BASE_URL=/`。浏览器仅通过网关访问接口，所有 `VITE_` 变量都不得包含密钥。
- 生产构建输出 `dist/`。独立静态部署时，网关上游需保留相同的接口路径，React 页面直接访问与刷新时应返回 `index.html`。请确保接口异常不会被改写成 HTML。

## 开发约定

- `src/pages/` 组合路由和功能。业务表单、校验和状态归 `src/features/` 管理。导航和工作台复用 `src/features/system/model/navigation.ts`。
- 所有接口在 `src/shared/api/modules/` 定义，统一通过 `src/shared/api/client.ts` 注入授权信息和处理响应。请求层通过独立的令牌与租户范围模块取值，避免与 Zustand 形成循环依赖。
- 平台管理员切换租户时，请求层取消旧范围内的请求，布局重新创建页面。切换前保存表单，退出或刷新后重新选择目标租户。后端负责校验权限和租户边界。
- 运行 `npm.cmd run lint` 检查代码，`npm.cmd run build` 执行 TypeScript 严格检查和 Vite 构建。
