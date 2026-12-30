# Jin AI · 企业级 AI 应用平台

`jin-ai-server` 用一个仓库管理 React 控制台与三个独立 Java 服务。当前提供平台登录、企业登录、角色与权限管理、[接入方登记与企业映射](docs/rag-design.md#client-registration)。运行服务已引入 Spring AI，当前只提供健康检查。模型调用、RAG 与理发店系统接入按[开发计划](docs/implementation-plan.md)推进。

[Nacos Docker 部署手册](docs/deployment/nacos-deployment.md) · [技术架构](docs/architecture.md) · [文档索引](docs/README.md) · [验收记录](docs/archive/completed-work-2026.md)

从[新窗口接续说明](docs/implementation-plan.md#新窗口从这里开始)选择下一项。学习时对照[理发店 RAG 设计](docs/rag-design.md)和[可离线打开的神经网络实验](docs/labs/embedding.html)。

## 已初始化的本机

在根目录用 PowerShell 执行。默认使用现有 PostgreSQL、Redis 和 MinIO。网关 JAR 已包含前端。**本机只需用 Compose 管理 Nacos**，无需再启动根目录 `compose.yaml` 中的数据服务。

```powershell
docker compose --env-file .env.nacos -f compose.nacos.yaml up -d
# 等 Nacos 就绪
.\scripts\dev.ps1 start -Nacos
.\scripts\dev.ps1 check
python scripts/nacos_dev.py check
```

| 服务 | 访问地址或资源 |
|---|---|
| Jin AI | [登录页](http://127.0.0.1:8090/login) · [网关转发的运行服务健康状态](http://127.0.0.1:8090/runtime/health) |
| 管理服务 | [接口文档](http://127.0.0.1:8091/doc.html) · [OpenAPI JSON](http://127.0.0.1:8091/v3/api-docs) |
| AI 运行服务 | [本地健康检查](http://127.0.0.1:8092/actuator/health) |
| Nacos | [控制台](http://127.0.0.1:18080/) · 客户端 8848 和 9848 |
| PostgreSQL | `127.0.0.1:5432/jin_ai_admin`，独立登录角色 `jin_ai_admin` |
| Redis | `127.0.0.1:6379`，逻辑库 `2`，请勿清空共享实例 |
| MinIO | `http://127.0.0.1:9000`，专用私有桶 `jin-ai-server`，使用桶级凭据 |

默认选择“平台登录”。既有管理员沿用已修改的密码。仅新库的初始 `admin` 使用 `ADMIN_INITIAL_PASSWORD`，首次登录后须改密。企业登录手动输入企业编码、用户名和密码，登录前不列出企业。平台管理员管理组织数据前需在顶部选择目标组织。

```powershell
# 停止脚本启动的 Java 进程，共享服务和 Nacos 保持运行
.\scripts\dev.ps1 stop
# 临时使用直连模式，不依赖注册中心
.\scripts\dev.ps1 start
.\scripts\dev.ps1 check
```

直连与 Nacos 两种模式之间切换时先停止 Java 服务。旧参数 `-WithDependencies` 只保留提示，不会启停共享服务。本地日志和 PID 在 `.local/`，管理端另有 `logs/`。原始备份位于 `.local/backups/`。不要将本机配置、密码、数据和备份提交到仓库。

## 新环境与生产配置

1. 准备 JDK 17、Maven 3.6.3+、Node.js 22.12+、npm、Python 3.10+。管理端依赖同级 `wj-framework` 或内部制品仓库。Docker Compose v2 用于本地 Nacos。
2. 首次使用时复制 [.env.example](.env.example) 为 `.env`，填写连接参数、独立的管理员及普通用户初始密码、至少 32 字节的随机 JWT 密钥。已有文件无需覆盖。脚本读取无引号的 KEY=value，进程环境变量优先。
3. 在 PostgreSQL 创建由专用角色持有的新库。**仅空库**依次执行 [schema.sql](jin-ai-admin/src/main/resources/schema.sql) 和 [init_data.sql](jin-ai-admin/src/main/resources/init_data.sql)，开发空库也可用 [data.sql](jin-ai-admin/src/main/resources/data.sql) 代替后者。既有管理库按版本顺序执行 [sql/update.sql](sql/update.sql) 中尚未应用的区块，菜单授权变更后重新登录。应用 SQL 自动初始化为 never。
4. 为 Redis 选择未使用的逻辑库。逻辑库仅区分键空间，仍共享内存、运维权限与故障范围。启用 MinIO 时先创建私有桶及仅有该桶访问权的服务账号，再设置 `MINIO_ENABLED=true`。其他系统使用各自的桶。
5. 按下方命令构建，首次使用 Nacos 先按[部署手册](docs/deployment/nacos-deployment.md)初始化。只用直连可跳过 Nacos。

```powershell
mvn -f ../wj-framework/pom.xml clean install -DskipTests
mvn clean verify -Pweb
.\scripts\dev.ps1 start
```

IDE 和生产环境直接启动 JAR 时不会读取本机脚本的 `.env` 文件。将 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_DATABASE`、`REDIS_PASSWORD`、`MINIO_ENABLED`、`MINIO_ENDPOINT`、`MINIO_BUCKET`、`MINIO_ACCESS_KEY`、`MINIO_SECRET_KEY` 及其他应用凭据由部署环境注入管理服务。直连上游可设置 `ADMIN_URI`、`RUNTIME_URI`。各服务默认监听回环地址，可按环境设置 `GATEWAY_BIND`、`ADMIN_BIND`、`RUNTIME_BIND` 和各自的 `_PORT`。生产环境另行规划注册 IP、命名空间、凭据、数据库和存储隔离。

如需一套独立的空白测试数据服务，[compose.yaml](compose.yaml) 使用 15432 和 16379。只在该场景单独执行 `docker compose -f compose.yaml up -d --wait`，将测试进程的 DB_URL、REDIS_PORT 改为对应端口并清除测试连接的 Redis 密码。该方式不会自动复制本机数据，独立容器模式未实测。

## 构建与验证

Windows 重新打包前先停止运行中的 JAR。仅改前端时使用 [Vite 开发模式](frontend/README.md)，端口为 5175。

```powershell
mvn clean verify                         # 仅 Java
mvn -pl jin-ai-runtime -am clean verify  # 单独验证 AI 运行服务
mvn clean verify -Pweb                   # 含 npm ci、tsc、Vite 和三个服务的测试
npm.cmd --prefix frontend run lint
python scripts/sync_init_data.py --check
```

开发约定见 [AGENTS.md](AGENTS.md)。每次迭代从[开发计划](docs/implementation-plan.md)挑一项，先说明原理和失败路径，再用最小实例验证。
