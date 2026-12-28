---
name: react-solo-architect
description: 在 React、Vite、TypeScript、Tailwind v4 和 Zustand 项目中开发页面、表单、路由与 API 集成；适用于各行业管理端。
---

# React 开发基座

先检查 package.json、tsconfig、现有 shared/ui 与邻近功能，不擅自升级依赖或换 UI 库。遵守根 AGENTS.md。

- pages 负责路由和组合，features/<name>/{ui,model} 承载功能，shared/ui 只放无业务语义组件。
- 请求函数唯一放 shared/api/modules；Axios 单例在 shared/api/client.ts，禁止依赖 Zustand，token 从 shared/lib/authToken 读取。
- 仅跨页面客户端状态进 store；列表数据留在功能内。路由用 createBrowserRouter、ProtectedRoute 和 PermissionRoute。
- 表单 schema 放 features/<name>/model/*Schemas.ts，useForm + zodResolver；错误通过 Field.error 与 Input.invalid 就近显示；异步提交使用 isSubmitting。
- 手机、邮箱、长度、枚举与后端校验同步；可选空串放行，清空可空值显式传 null；禁止以 undefined 表示清空。
- 数字编辑用 text + inputMode + 正则承载输入中间态；提交转换后用 zod 校验。日期用 date，时刻用 date + time；不使用 datetime-local 或额外日期库。
- 查询文本框使用 Input clearable；复用 useDebounce，不在清除回调重复发请求。
- 新请求补齐 loading/error/empty，捕获取消和异常，卸载或切换筛选后防止旧响应覆盖；租户版跟随顶部作用域。
- 复用 Table、Pagination、Modal、ConfirmDialog、Card；详情以卡片分区，操作放标题行；长数值独占行；暂无值统一“暂无”。
- Tailwind v4 入口 @import 'tailwindcss'；主题在 @theme，深色采用 html.dark，遵循现有语义颜色。
- 修改后运行 npm run build 与 npm run lint；涉及流程时验证权限、错误提示、窄屏与键盘操作。
