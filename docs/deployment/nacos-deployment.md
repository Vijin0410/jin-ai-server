# Jin AI · Nacos Docker 部署手册

适用于本机单节点开发环境。命令在 `jin-ai-server` 根目录用 PowerShell 执行。Nacos 使用 [compose.nacos.yaml](../../compose.nacos.yaml)，Compose 项目名为 `jin-ai-registry`，与数据服务分开管理。已有开发机从「日常启动」开始。

## 日常启动

```powershell
Set-Location H:\ownProject\jin-ai-server
docker compose --env-file .env.nacos -f compose.nacos.yaml up -d
docker compose --env-file .env.nacos -f compose.nacos.yaml ps
# 等控制台可用且初始化完成后执行
.\scripts\dev.ps1 start -Nacos
.\scripts\dev.ps1 check
python scripts/nacos_dev.py check
Invoke-RestMethod http://127.0.0.1:8090/runtime/health
```

[控制台](http://127.0.0.1:18080/) 管理员用户名为 `nacos`，密码取本地 `.env.nacos` 的 `NACOS_ADMIN_PASSWORD`。三个 Java 进程使用开发账号 `jinai-dev`，平台 [Jin AI 登录入口](http://127.0.0.1:8090/login) 用独立的业务账号。切换运行模式前先停止 Java 服务。

## 先理解请求如何到达服务

假设店员打开 AI 助手，客户端先检查运行服务是否在线。浏览器请求网关 `GET /runtime/health`，网关将路径改成 `/actuator/health`，从已订阅的 `jin-ai-runtime` 实例中挑一个并直接发起 HTTP 请求。Nacos 给出实例地址，Spring Cloud LoadBalancer 负责选择实例。注册中心出现了服务名，也不意味着该服务所有接口都对外开放。

配置中心独立工作。三个启动模块通过 `application-nacos.yml` 中的 `spring.config.import` 获取各自的 YAML。示例配置把 `jin-environment` 写入注册元数据。因此自检可以同时验证配置是否可读、实例是否健康、远程配置是否在 Java 端生效。当前运行服务只提供健康检查，尚未接入模型。

| 项目 | 开发环境 |
|---|---|
| 服务端 | Nacos 3.3.0，standalone，内置存储，Docker 命名卷持久化 |
| Java | JDK 17、Boot 3.5.16、Cloud 2025.0.3、Cloud Alibaba 2025.0.0.0、Nacos Client 3.0.3 |
| 控制台 | 宿主机 127.0.0.1:18080 → 容器 8080 |
| 客户端主端口 | 宿主机 127.0.0.1:8848 → 容器 8848 |
| 客户端 gRPC | 宿主机 127.0.0.1:9848 → 容器 9848，主端口加 1000 |
| 注册与配置 | 命名空间 ID `jin-ai-dev`，分组 `JIN_AI` |
| Data ID | [jin-ai-admin.yaml](../../deploy/nacos/jin-ai-admin.yaml)、[jin-ai-gateway.yaml](../../deploy/nacos/jin-ai-gateway.yaml)、[jin-ai-runtime.yaml](../../deploy/nacos/jin-ai-runtime.yaml) |

参考 [Nacos Docker 快速开始](https://nacos.io/docs/latest/quickstart/quick-start-docker/)、[Spring Cloud Alibaba 兼容版本](https://sca.aliyun.com/docs/2025.x/overview/version-explain/) 和 [Spring Cloud 接入方式](https://sca.aliyun.com/docs/2025.x/user-guide/nacos/quick-start/)。

## 首次部署

准备 Docker Desktop（Linux 容器）、Docker Compose v2、Python 3.10+。先按[根目录说明](../../README.md)准备管理服务数据和三个可执行 JAR。根目录的 `.env` 用于管理服务，`.env.nacos` 用于本地注册中心与客户端。均由 Git 忽略。不要将文件放入前端目录或输出完整 Compose 展开配置。

### 1. 生成本地密钥并启动容器

```powershell
docker version
docker compose version
python scripts/init_nacos_env.py
docker compose --env-file .env.nacos -f compose.nacos.yaml config -q
docker pull nacos/nacos-server:v3.3.0
docker compose --env-file .env.nacos -f compose.nacos.yaml up -d --pull never
docker compose --env-file .env.nacos -f compose.nacos.yaml ps
```

[生成脚本](../../scripts/init_nacos_env.py) 仅适用于空环境，已有文件时停止并保留原值。容器启用客户端、管理 API 与控制台鉴权。管理员密码保存在初始化后的数据卷中。只更改文件不会重设密码。备份数据卷时还要安全保管对应的密钥。

**Docker Hub 连接异常时本机实测的备用路径**。以下为 Linux AMD64 平台，用 Docker Hub 官方标签对应的架构摘要固定内容。不同版本或架构需要重新核实摘要。已成功拉取官方镜像时跳过本节。

```powershell
$source = 'docker.m.daocloud.io/nacos/nacos-server@sha256:8fa4724afe798993366ff5c1c648f0e30c8df4b49a2b605c84b6816be5bd320c'
docker pull $source
docker image inspect $source --format '{{.Id}}'
docker tag $source nacos/nacos-server:v3.3.0
docker compose --env-file .env.nacos -f compose.nacos.yaml up -d --pull never
```

### 2. 初始化开发空间

仅在首次创建的本机实例上初始化。容器显示 Running 后，等控制台可访问，再执行下列命令。先确认 8848 对应上一步的本项目容器。

```powershell
curl.exe -sL -o NUL -w "%{http_code}" http://127.0.0.1:18080/
python scripts/nacos_dev.py init
```

[初始化脚本](../../scripts/nacos_dev.py) 只接受 `127.0.0.1:8848` 和 `jin-ai-dev`。首次初始化管理员、命名空间、开发用户、角色及组权限，并发布缺失的三个 Data ID。再次执行会保留已发布的内容。若首次启动时服务还没就绪，等待启动完成再运行。已有实例登录失败时核实本地密钥和卷的对应关系，不要重建卷。

开发用户权限范围为 `jin-ai-dev:JIN_AI:*` 的读写。线上应将配置发布、配置读取和服务注册权限分开。Java 进程无需管理员密码、服务端鉴权密钥或节点身份密钥。

### 3. 启动并验证

如果当前已经运行直连版，先执行 `.\scripts\dev.ps1 stop`。然后执行日常启动命令。正常情况下自检会报告三个实例。

```text
jin-ai-admin config OK ['127.0.0.1:8091 jin-ai-dev']
jin-ai-runtime config OK ['127.0.0.1:8092 jin-ai-dev']
jin-ai-gateway config OK ['127.0.0.1:8090 jin-ai-dev']
```

还可以在 IDE 中为每个进程注入 `SPRING_PROFILES_ACTIVE=nacos`、`NACOS_SERVER_ADDR`、`NACOS_USERNAME`、`NACOS_PASSWORD`、`NACOS_NAMESPACE` 和 `NACOS_REGISTER_IP`。管理服务额外注入自身数据连接设置。IDE 直接启动时不会自动读取本项目 PowerShell 脚本使用的文件。

## 停止、重启与回退

```powershell
# 只停 Java 服务，不动数据库、缓存、文件或注册中心
.\scripts\dev.ps1 stop
# 有需要才停 Nacos，保留数据卷
docker compose --env-file .env.nacos -f compose.nacos.yaml stop
# 回到本机固定地址直连
.\scripts\dev.ps1 start
.\scripts\dev.ps1 check
```

切回 Nacos 使用日常启动命令，先停止直连进程。日常检查容器和日志可用以下命令。日志可能包含敏感信息，分享前先脱敏。

```powershell
docker compose --env-file .env.nacos -f compose.nacos.yaml logs --tail 60 nacos
docker compose --env-file .env.nacos -f compose.nacos.yaml restart nacos
docker compose --env-file .env.nacos -f compose.nacos.yaml ps
```

重启容器后等待客户端重新连接并执行 `python scripts/nacos_dev.py check`。不要删除数据卷。直接执行根目录 `docker compose up` 会选择另一份数据服务配置，本机共享数据服务时无需执行。

## 环境隔离与排错

| 现象 | 检查方法 |
|---|---|
| 控制台可用，客户端连接失败 | 客户端连接 8848，同时确保 9848 TCP 可达。18080 仅供浏览器使用 |
| 配置找不到 | 核对命名空间 ID、分组及完整文件名，包括 .yaml 后缀。配置中心与注册中心需使用同一个环境 |
| 服务已注册但网关转发失败 | 检查注册 IP、实例端口和健康状态。只有 Java 进程都在同一宿主机时才使用回环地址 |
| 直连能访问，发现模式无实例 | 核对是否用 `-Nacos` 启动，等待实例列表刷新，再检查 `.local/gateway.log` 和自检输出 |
| 修改仓库 YAML 后控制台未变 | 初始化脚本会保留已发布内容。使用控制台审核并发布变更，必要时用版本历史回滚。部分属性需重启应用 |
| 登录页无企业列表 | 这是预期行为。企业用户手输管理员提供的企业编码，平台登录固定使用 default |

开发、测试、生产命名空间 ID 分别约定为 `jin-ai-dev`、`jin-ai-test`、`jin-ai-prod`。线上与测试环境分别配置独立的凭据、地址及授权，使用同名 Data ID 时将环境标记设置为所属命名空间。这里的命名空间用于部署隔离，业务企业权限由管理服务校验。不要用本机初始化脚本连接生产环境。

生产部署需在内网安排高可用集群、外置数据库、备份恢复与凭据轮换。独立域名、服务地址、数据库、Redis、MinIO 和模型密钥按环境注入。参考 [Nacos 部署最佳实践](https://nacos.io/docs/latest/manual/admin/deployment/deployment-best-practices/)。本机单节点未做生产集群验收。

**小练习**。运行 `python scripts/nacos_dev.py check`，再访问网关 `/runtime/health`。试着解释为什么注册信息里运行服务的端口为 8092，浏览器却访问 8090。
