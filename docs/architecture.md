# 架构与技术选择

## 一个仓库，三个进程

```mermaid
flowchart LR
  B["浏览器"] --> G["jin-ai-gateway · 8090"]
  G -->|静态资源| F["React 控制台"]
  G -->|"/auth/** 与 /api/v1/**"| A["jin-ai-admin · 8091"]
  A --> U["jin-ai-auth → jin-ai-system"]
  U --> P[("jin_ai_admin")]
  U --> C[("独立 Redis")]
  G -->|"GET /runtime/health"| R["jin-ai-runtime · 8092"]
  S["未来的理发店后端"] -.-> G
  G -.->|未来的授权调用| R
  R -.-> V[("独立知识库与 pgvector")]
  R -.-> M["模型服务"]
```

实线代表当前已搭建的连接，虚线代表规划。前端制品随网关发布，网关保留管理端 JWT，由管理服务校验。运行服务仅由一个 GET 路由映射至健康检查，移除 Authorization、Cookie 和 X-Tenant-Id。当前无模型业务入口。

## 为什么这样拆

- **管理服务**负责管理员账号、组织、角色、菜单、字典和租户开通。开通租户会同时创建默认角色、管理员和授权关系。认证与系统管理共享这些表和事务，因此 auth 和 system 保留为同一服务的内部 Maven 库。企业后续接入统一身份中心时再评估抽离认证。
- **运行服务**隔离模型 SDK、外部调用延迟和未来的并发压力。独立发布和扩容，当前不依赖管理数据库、Redis、MinIO 或模型密钥。Spring AI BOM 负责版本对齐。引入 ChatClient 和 OpenAI 适配库后仍需显式配置模型。当前没有自动创建模型客户端的 starter。
- **网关**用 Spring Cloud Gateway WebFlux 转发，服务地址来自配置。开发时用 Vite 代理到网关。服务数量增长或环境需要动态发现时，再选择平台 DNS、注册中心或配置中心。
- **前端**由 pages 组合 feature，状态放在所属功能内。跨页会话用 Zustand。API 集中在 shared/api，令牌通过独立模块读取，避免客户端依赖 store 形成循环。

## 依赖基线

| 位置 | 版本与范围 | 选择依据 |
|---|---|---|
| 根 Maven | Java 17，Spring Boot 3.5.16 | [Spring AI 兼容表](https://github.com/spring-projects/spring-ai) 将 1.1.x 对应到 3.5.x，保留 Java 17 开发环境 |
| gateway | Spring Cloud 2025.0.3，Gateway 4.3.5 | 仅网关导入 Cloud BOM，避免混用管理端 MVC 和网关 WebFlux 应用栈 |
| admin | wj-framework 1.0.0-SNAPSHOT，MyBatis-Plus 3.5.6，MapStruct 1.5.5.Final，Lombok | 复用租户模板。工程内对齐 Redisson 3.52.0 的 Spring Data 3.5 适配及 springdoc 2.8.17，未改动共享框架 |
| runtime | Spring AI 1.1.8 | [官方发布说明](https://spring.io/blog/2026/06/12/spring-ai-1-1-8-1-0-9-avaialble-now/)与 [BOM 用法](https://docs.spring.io/spring-ai/reference/1.1/getting-started.html)。按需求再引入向量库、解析器与 MCP |
| frontend | React 19、TypeScript 6、Vite 8、Tailwind v4 | 保留模板组件与校验，精确版本由 package-lock.json 固定 |

## 多租户与多应用

建议由同一运营方管理的多个系统共享平台。每个系统独立登记应用，隔离授权、限流和计量。需要专网、存储分离、模型本地化或独立升级的客户可以单独部署同一套制品。独立部署时数据库、缓存、索引、日志、备份与凭证都要随环境隔离。

选用 wj-admin-tenant 是因为租户标识已贯穿管理账号、登录态和管理数据查询。当前平台 ROOT 可切换目标租户，普通账号跟随登录租户。未来还需要区分三个维度。

| 维度 | 例子 | 后续策略 |
|---|---|---|
| 平台租户 | 一家美业集团 | 控制知识、配置及运营归属 |
| 调用应用 | 理发店后台、培训系统 | 用应用身份与外部租户编号映射平台租户。两个系统的编号 1 可以指向不同组织 |
| 业务用户 | 二号店店员 | 业务后端确认用户、门店与角色。运行服务取业务授权与平台授权的交集，检索前限制范围，查看引用时复核 |

**示例推演**。店员问“积分关了，老单还能退分吗”。先识别业务系统和租户，再限制到店员有权限的资料，从有效规则里找到旧单退款条款。若只看到新交易规则，回答应说明资料不足。摘要和引用都不能带出另一家公司的文本。当前只验证了管理端身份链路，后续实验见[开发计划](implementation-plan.md)。

## 对照学习

参考 [Yudao Cloud AI](https://github.com/YunaiV/yudao-cloud/tree/master/yudao-module-ai) 的模块职责划分与 [Spring AI Alibaba](https://github.com/alibaba/spring-ai-alibaba) 的工作流组织。先让运行服务有稳定契约和验收题集，出现第二个调用方后再评估独立 SDK。数据入库作业有明确吞吐和隔离要求时，再将其独立部署。
