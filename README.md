# jin-ai-server

多租户 AI 应用平台。一个仓库管理 React 前端和 Java 微服务。当前可登录、改密、开通租户、分配角色和管理权限。运行服务已引入 Spring AI，只有健康检查。模型调用、问答、RAG 与理发店接入按计划逐项开发。

[架构与依赖](docs/architecture.md) · [开发计划](docs/implementation-plan.md) · [文档索引](docs/README.md) · [实测记录](docs/archive/completed-work-2026.md)

## 本机使用

在项目根目录打开 Windows PowerShell。网关 JAR 已包含前端资源。

```powershell
.\scripts\dev.ps1 start -WithDependencies
.\scripts\dev.ps1 check
```

打开 [控制台](http://127.0.0.1:8090/login)，选择“平台”（编码 `default`），输入 `admin` 和根目录 `.env` 中的 `ADMIN_INITIAL_PASSWORD`。首次登录强制改密，重启不会覆盖新密码。管理用户、角色、部门或字典前，在顶部选择目标租户。

| 地址 | 内容 |
|---|---|
| [8090](http://127.0.0.1:8090/) | 控制台、同源 API、[运行服务健康状态](http://127.0.0.1:8090/runtime/health) |
| [8091](http://127.0.0.1:8091/doc.html) | 管理服务内部接口文档与 [OpenAPI JSON](http://127.0.0.1:8091/v3/api-docs) |
| [8092](http://127.0.0.1:8092/actuator/health) | 运行服务进程健康状态，无法据此判断模型可用性 |
| [5175](http://127.0.0.1:5175/login) | 前端开发时手动启动 Vite 后使用 |

```powershell
# 仅停止脚本启动的三个 Java 进程，便于重新打包
.\scripts\dev.ps1 stop
# 连同本项目开发数据库和缓存一起停止，保留数据
.\scripts\dev.ps1 stop -WithDependencies
```

本机使用独立 PostgreSQL 18 数据目录 `.local/pg` 和独立 Redis 进程。脚本识别本机未跟踪的 `.local/native.json`，只在指定 `-WithDependencies` 时管理依赖。日志与 PID 在 `.local/`，管理端另有 `logs/`。保留含开发数据库的 `.local/`。原生实例和 Docker Compose 使用相同端口，请只启用其中一套。

## 从新环境开始

准备 JDK 17、Maven 3.6.3 或更高版本、Node.js 22.12+、npm 和 Docker Compose。Python 3.10+ 用于种子校验。管理服务依赖同级 `wj-framework`，先安装到本地 Maven 仓库或配置内部制品仓库。

```powershell
mvn -f ../wj-framework/pom.xml clean install -DskipTests
# 仅新环境执行一次，生成四个独立随机值，已有文件不会覆盖
python -c "import secrets; f=open('.env','x'); [print(k+'='+secrets.token_hex(n),file=f) for k,n in [('DB_PASSWORD',24),('ADMIN_INITIAL_PASSWORD',16),('DEFAULT_USER_PASSWORD',16),('JWT_SECRET',40)]]; f.close()"
mvn clean verify -Pweb
.\scripts\dev.ps1 start -WithDependencies
```

无 `.local/native.json` 时，`-WithDependencies` 调用 [compose.yaml](compose.yaml) 启动 PostgreSQL 18 与 Redis 7。首次空卷按顺序执行 `jin-ai-admin/src/main/resources/schema.sql` 和 `init_data.sql`。已有卷跳过初始化。修改 `.env` 不会重置库内密码。仅在新库使用初始化脚本。自行准备的开发空库可用 `data.sql` 代替 `init_data.sql`。Spring SQL 初始化为 never。

IDE 或 Linux 可先执行 `docker compose up -d --wait`，再分别运行三个启动类，或在各自终端执行以下命令。只给管理服务注入 [.env.example](.env.example) 列出的四个环境变量。直接启动 Java 不会自动加载根目录 `.env`。

```sh
java -jar jin-ai-admin/target/jin-ai-admin-0.1.0-SNAPSHOT.jar
java -jar jin-ai-runtime/target/jin-ai-runtime-0.1.0-SNAPSHOT.jar
java -jar jin-ai-gateway/target/jin-ai-gateway-0.1.0-SNAPSHOT.jar
```

脚本使用默认端口和无引号 KEY=value。环境变量优先。管理库默认 `127.0.0.1:15432/jin_ai_admin`，用户名 `jin_ai_admin`，Redis 默认 `127.0.0.1:16379` 的 DB 0。可覆盖 `DB_URL`、`DB_USERNAME`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_DATABASE` 和 `SPRING_DATA_REDIS_PASSWORD`。网关上游用 `ADMIN_URI` 和 `RUNTIME_URI`。各进程的 `GATEWAY_BIND`、`ADMIN_BIND`、`RUNTIME_BIND` 默认只监听本机，端口用同前缀的 `_PORT` 控制。跨主机部署时只对外提供受保护的网关入口。

## 构建与验证

Windows 重新打包前先停止运行中的 JAR。仅改前端可直接使用 Vite，详见[前端说明](frontend/README.md)。

```powershell
mvn clean verify                         # 仅 Java，前端用 Vite
mvn -pl jin-ai-runtime -am clean verify  # 单独验证 AI 服务
mvn clean verify -Pweb                   # 含 npm ci、tsc、Vite 和三个服务的测试
npm.cmd --prefix frontend run lint
python scripts/sync_init_data.py --check
```

每次迭代从[需求计划](docs/implementation-plan.md)挑一项，先说明原理和失败路径，再用最小实例验证。开发约定见 [AGENTS.md](AGENTS.md)。
