# 架构与技术选择

## 一个仓库，三个进程

```mermaid
flowchart LR
  B["浏览器"] --> G["jin-ai-gateway · 8090"]
  G -->|静态资源| F["React 控制台"]
  G -->|"/auth/** 与 /api/v1/**"| A["jin-ai-admin · 8091"]
  A --> U["jin-ai-auth → jin-ai-system"]
  U --> P[("jin_ai_admin")]
  U --> C[("本机 Redis · DB 2")]
  G -->|"GET /runtime/health"| R["jin-ai-runtime · 8092"]
  S["未来的理发店后端"] -.-> G
  G -.->|未来的授权调用| R
  R -.-> V[("独立知识库与 pgvector")]
  R -.-> M["模型服务"]
```

实线表示平台基础连接，虚线表示后续 AI 业务。前端制品随网关发布，网关保留管理端 JWT，由管理服务校验。运行服务仅由一个 GET 路由映射至健康检查，移除 Authorization、Cookie 和 X-Tenant-Id。当前无模型业务入口。下文的服务发现、本机资源与登录入口为 P0.5 目标，各环境验证状态见[开发计划](implementation-plan.md)。

## 为什么这样拆

- **管理服务**负责管理员账号、组织、角色、菜单、字典和租户开通。开通租户会同时创建默认角色、管理员和授权关系。认证与系统管理共享这些表和事务，因此 auth 和 system 保留为同一服务的内部 Maven 库。企业后续接入统一身份中心时再评估抽离认证。
- **运行服务**隔离模型 SDK、外部调用延迟和未来的并发压力。独立发布和扩容，当前不依赖管理数据库、Redis、MinIO 或模型密钥。Spring AI BOM 负责版本对齐。引入 ChatClient 和 OpenAI 适配库后仍需显式配置模型。当前没有自动创建模型客户端的 starter。
- **网关**用 Spring Cloud Gateway WebFlux 转发。开发时用 Vite 代理到网关，直连和服务发现沿用同一组显式路由。服务注册不会自动开放业务入口。
- **前端**由 pages 组合 feature，状态放在所属功能内。跨页会话用 Zustand。API 集中在 shared/api，令牌通过独立模块读取，避免客户端依赖 store 形成循环。

## 依赖基线

| 位置 | 版本与范围 | 选择依据 |
|---|---|---|
| 根 Maven | Java 17，Spring Boot 3.5.16 | [Spring AI 兼容表](https://github.com/spring-projects/spring-ai) 将 1.1.x 对应到 3.5.x，保留 Java 17 开发环境 |
| 三个启动服务 | Spring Cloud 2025.0.3，Spring Cloud Alibaba 2025.0.0.0 | 注册发现和配置读取使用相同的依赖基线。网关使用 WebFlux，管理服务保留 MVC |
| 服务发现与配置 | Nacos Server 3.3.0，独立 Docker Compose | 服务端与 Java 客户端依赖分别管理，服务端版本不用于指定客户端 SDK |
| admin | wj-framework 1.0.0-SNAPSHOT，MyBatis-Plus 3.5.6，MapStruct 1.5.5.Final，Lombok | 复用租户模板。工程内对齐 Redisson 3.52.0 的 Spring Data 3.5 适配及 springdoc 2.8.17，未改动共享框架 |
| runtime | Spring AI 1.1.8 | [官方发布说明](https://spring.io/blog/2026/06/12/spring-ai-1-1-8-1-0-9-avaialble-now/)与 [BOM 用法](https://docs.spring.io/spring-ai/reference/1.1/getting-started.html)。按需求再引入向量库、解析器与 MCP |
| frontend | React 19、TypeScript 6、Vite 8、Tailwind v4 | 保留模板组件与校验，精确版本由 package-lock.json 固定 |

## 直连与 Nacos 服务发现

默认直连适合在一台开发机上逐个启动服务。启用 `nacos` profile 可学习实例注册、服务发现、配置管理与多实例路由。部署步骤见 [Nacos 独立部署手册](deployment/nacos-deployment.md)。

| 网关入口 | 默认直连目标 | Nacos 模式目标 |
|---|---|---|
| `/auth/**`、`/api/v1/**` | `http://127.0.0.1:8091` | `lb://jin-ai-admin` |
| `GET /runtime/health` | `http://127.0.0.1:8092/actuator/health` | `lb://jin-ai-runtime`，路径改写为 `/actuator/health` |

1. **注册与发现**。在发现模式下，网关、管理服务和运行服务将自己的服务名、可达地址和端口注册到同一环境。Nacos 提供实例列表，网关中的 Spring Cloud LoadBalancer 从可用实例中选取一个，再直接转发请求。Nacos 不转发业务请求。单个实例只能验证寻址，至少两个实例才能观察请求分配。
2. **配置读取**。配置中心按命名空间、组和 Data ID 区分配置。注册成功只能说明实例已登记，仍需核对应用实际读取的配置。配置发布后哪些值可动态生效，以应用绑定与刷新机制为准。敏感值由部署环境注入，示例配置不保存凭据。
3. **环境边界**。开发、测试和生产分别使用命名空间 ID `jin-ai-dev`、`jin-ai-test`、`jin-ai-prod`，配置和发现的组均为 `JIN_AI`。同一环境的服务选择一致的命名空间与组。命名空间隔离环境，业务系统与企业权限由应用校验。
4. **运维边界**。本机用独立 `compose.nacos.yaml` 部署 Nacos。浏览器访问控制台端口 18080，Java 客户端配置主端口 8848，另需连通 gRPC 9848。三项检查各自独立。宿主机回环地址只适用于同机进程，跨主机或容器部署要按网络拓扑设置可达地址。开发单节点未覆盖生产高可用。

## 本机数据服务

本机优先复用 `127.0.0.1` 上已有的三个实例，Nacos 单独运行。管理服务使用 PostgreSQL 5432，库名和角色均为 `jin_ai_admin`，不连接理发店业务库。Redis 6379 选用逻辑库 2，仍与同实例的其他逻辑库共享内存、故障和管理权限。文件能力使用 MinIO 9000 的私有桶 `jin-ai-server`，访问文件仍需检查业务权限。管理库、缓存、文件桶与后续向量索引各有用途，P0.5 未引入知识库或模型调用。

## 登录与组织识别

Jin AI 控制台登录后进入“AI 应用平台”首页。平台登录为默认模式。企业用户切换到企业登录后填写企业编码、用户名和密码，管理服务在对应企业下认证。企业编码仅用于定位登录组织，错误或无效编码不能自动回退到平台身份。匿名入口不提供公开组织列表。已登录的平台 ROOT 可按授权切换管理目标租户，普通账号的租户来自已验证的登录身份。

## 多系统身份映射

建议由同一运营方管理的多个系统共享平台。每个系统独立登记调用方，隔离授权、限流和计量。需要专网、存储分离、模型本地化或独立升级的客户可以单独部署同一套制品。独立部署时数据库、缓存、索引、日志、备份与凭证都要随环境隔离。

管理端已有[接入方登记和企业映射](rag-design.md#client-registration)，记录归平台管理，`targetTenantId` 表示映射到的企业。管理端的企业编码、JWT 及 ROOT 操作租户请求头只适用于管理端。后续 AI 接口要独立校验业务调用方和最终用户的授权。

| 标识 | 归属与含义 | 用途 |
|---|---|---|
| `clientId` | 平台给接入的业务后端分配的调用方标识 | 经服务身份验证后确认请求来自哪个系统 |
| `externalTenantId` | 业务系统内部的企业编号 | 由可信业务后端从当前登录态取得，只在该调用方范围内有意义 |
| `tenantId` | Jin AI 内部的平台租户标识 | 由平台按前两项解析，确定知识、配置与用量的企业归属 |
| `appId` | 平台中的 AI 应用标识，如“制度问答” | 确认应用归属、启停状态、调用方授权及绑定的知识库 |

**映射示例（假设数据）**

| clientId | externalTenantId | tenantId | 已授权的 appId |
|---|---|---|---|
| salon | 1 | 101 | salon-policy |
| erp | 1 | 202 | erp-guide |
| training | 9 | 101 | onboarding |

平台使用 `(clientId, externalTenantId) → tenantId` 的唯一有效映射，再校验该调用方能否访问此租户下的 `appId`。同号外部租户可以属于不同企业。两个系统即使明确绑定同一企业，也需分别授权才能共享同一 AI 应用。映射缺失、冲突、停用或越权直接拒绝，不能回退到默认企业。

运行服务对平台授权与业务后端确认的用户、门店、角色范围取交集。检索前限定可见知识库、文档与生效版本，查看引用时复核。会话与缓存的隔离范围需包含调用方、平台租户、AI 应用和最终用户，门店切换或权限变更时重新核验。浏览器自报编号、管理端切换租户请求头或模型输出都不能单独授予业务权限。

**示例推演**。店员问“积分关了，老单还能退分吗”。先识别业务系统和租户，再限制到店员有权限的资料，从有效规则里找到旧单退款条款。若只看到新交易规则，回答应说明资料不足。摘要和引用都不能带出另一家公司的文本。当前只验证了管理端身份链路，后续实验见[开发计划](implementation-plan.md)。

## 对照学习

参考 [Yudao Cloud AI](https://github.com/YunaiV/yudao-cloud/tree/master/yudao-module-ai) 的模块职责划分与 [Spring AI Alibaba](https://github.com/alibaba/spring-ai-alibaba) 的工作流组织。先让运行服务有稳定契约和验收题集，出现第二个调用方后再评估独立 SDK。数据入库作业有明确吞吐和隔离要求时，再将其独立部署。
