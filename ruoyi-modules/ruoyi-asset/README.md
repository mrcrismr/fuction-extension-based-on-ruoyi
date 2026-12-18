# Asset 资产管理模块（ruoyi-asset）

本模块是 RuoYi-Vue-Plus 6.X 下的**设备资产全生命周期管理**子模块，覆盖设备台账、告警、工单、能耗数据采集/聚合与 AI 能耗诊断。

> 状态：Phase 1 ~ Phase 4 已全部实现；「MQTT 上报 → Redis 缓存 → 告警 → 工单审批 → 设备状态恢复」与「明细落库 → 小时/日聚合 → AI 能耗诊断」两条端到端链路均已实测通过。

---

## 一、模块概述

Asset 模块面向「设备资产 + 能耗」场景，提供从**设备接入 → 数据采集 → 指标聚合 → 告警处置 → AI 诊断**的完整闭环：

```
设备(MQTT 上报) → Redis 实时缓存 → 明细落库 → 小时/日聚合 → AI 能耗诊断
                                    ↘ 告警规则匹配 → 告警记录 → 工单
```

### 数据冷热分层

| 层 | 表 | 保留策略 | 用途 |
|---|---|---|---|
| 热 | `asset_device_metrics` | 30 天（每日清理） | 时序明细，append-only |
| 温 | `asset_device_metrics_hour` / `_day` | 长期 | 统计聚合 |
| 冷 | 清理后的明细 | 30 天前删除 | 释放空间 |

---

## 二、技术栈

| 类别 | 技术 | 说明 |
|---|---|---|
| 语言/运行时 | Java 21、Spring Boot 4.1.0 | 项目统一版本 |
| ORM | MyBatis-Plus + MapStruct-Plus | `BaseMapperPlus` 单表 CRUD，复杂统计走 XML |
| 权限 | Sa-Token | `@SaCheckPermission` 接口级鉴权 |
| 任务调度 | SnailJob | `@JobExecutor` 分布式定时任务 |
| 设备接入 | MQTT | `AssetDeviceMqttListener` 订阅设备遥测 |
| 实时缓存 | Redis | 实时指标临时缓存 + 批量落库 |
| AI | Spring AI 2.0（OpenAI Starter）| `ChatClient` 调用 DeepSeek 模型 |
| 数据存储 | MySQL | 明细/小时聚合/日聚合三层表 |

---

## 三、模块架构

```
ruoyi-asset
├── controller/        # 入站适配层（HTTP REST，薄控制器）
│   ├── AssetDeviceController        设备台账
│   ├── AssetDeviceGroupController   设备分组
│   ├── AssetFirmwareController      固件管理
│   ├── AssetAlarmController         告警记录
│   ├── AssetAlarmRuleController     告警规则
│   ├── AssetWorkOrderController     工单
│   └── AssetEnergyDiagnosisController  AI 能耗诊断
├── service/           # 业务接口 + impl 实现
├── mapper/            # 数据访问（单表 BaseMapperPlus / 聚合走 XML）
├── domain/            # 实体 + BO + VO
├── job/               # SnailJob 定时任务
│   ├── RealtimeFlushJob      实时数据落明细
│   ├── HourlyAggregateJob    小时聚合
│   └── DailyArchiveJob       日聚合 + 过期清理
├── listener/          # AssetDeviceMqttListener（MQTT 设备接入）
├── alarm/             # AssetAlarmRuleMatcher（规则匹配）+ AlarmOperator
└── constant/          # AssetRedisKeys（Redis key 常量）
```

### 分层设计原则

- **Controller 与 Job 是平级入站适配器**：Controller 走 HTTP + Sa-Token（有登录上下文），Job 走 SnailJob RPC 回调（无 HTTP 上下文），二者都只做编排，业务逻辑下沉 Service。
- **单表查询走 LambdaQueryWrapper，跨表聚合统计走 Mapper XML**：XML 必须放 `resources/mapper/asset/` 且以 `Mapper.xml` 结尾，否则 `classpath*:mapper/**/*Mapper.xml` 通配符匹配不到。
- **XML 与 Java 的对应关系**：`@MapperScan` 扫接口生成代理 Bean → `mapperLocations` 加载 XML → `namespace`(接口全限定名) + `id`(方法名) 缝合两者 → `@Param("x")` ↔ `#{x}`、`resultMap` 的 `column` ↔ `property` 对齐参数与结果。

---

## 四、功能清单

### 1. 设备台账管理（Phase 2）
- 设备 CRUD、分页/导出、按分组/SN 查询
- 设备分组（树形）、固件版本管理

### 2. 告警与工单（Phase 3）
- 告警规则 CRUD（阈值/级别/启停，级别字典 `1` 提示 / `2` 一般 / `3` 严重 / `4` 紧急）
- 实时数据匹配规则 → 生成告警记录（同设备同指标 5 分钟窗口去重），并把设备状态置为告警
- 紧急告警自动发起 `alarmRepair` 工作流工单（warm-flow）；审批完成（`completeTask`）后回写工单状态、告警「已处理」、设备状态恢复在线

### 3. 实时数据接入（Phase 4.1）
- MQTT 监听设备遥测 → 写入 Redis 实时缓存（key 常量在 `AssetRedisKeys`）并触发告警规则匹配；HTTP 上报接口 `POST /asset/device/realtime/{deviceSn}` 走同一套「写缓存 + 匹配」逻辑
- `RealtimeFlushJob` 定时把 Redis 数据批量落明细表 `asset_device_metrics`；按「设备 + 采集时间」幂等跳过已落库快照，避免同一份数据重复写入

### 4. 能耗聚合（Phase 4.2）
- `HourlyAggregateJob`：按小时窗口 `GROUP BY device_id, metric_name, tenant_id` 聚合明细 → `asset_device_metrics_hour`
- `DailyArchiveJob`：按自然日聚合小时表 → `asset_device_metrics_day`，并清理 30 天前明细
- **覆盖写幂等**：先删窗口旧数据 → 再 `insertBatch`，配唯一键兜底
- **加权平均还原**：日聚合 `avg = SUM(avg_value*count)/SUM(count)`，不能直接 `AVG(avg_value)`

### 5. AI 能耗诊断（Phase 4.3）
- `GET /asset/energy/diagnose/{deviceSn}`：按设备 SN 取近 7 天 power 数据 → 按天压缩成文本 → `ChatClient` 调 DeepSeek → 返回能耗异常分析与节能建议
- IP 限流兜底（`@RateLimiter` 60 秒 10 次，防 token 成本失控）

---

## 五、数据库表

| 表名 | 用途 | 唯一键 |
|---|---|---|
| `asset_device` | 设备台账 | — |
| `asset_device_group` | 设备分组 | — |
| `asset_firmware` | 固件版本 | — |
| `asset_alarm_rule` | 告警规则 | — |
| `asset_alarm` | 告警记录 | — |
| `asset_work_order` | 工单 | — |
| `asset_device_metrics` | 设备指标明细（时序，append-only） | — |
| `asset_device_metrics_hour` | 小时聚合 | `uk_device_metric_stat(device_id, metric_name, stat_time)` |
| `asset_device_metrics_day` | 日聚合 | `uk_device_metric_date(device_id, metric_name, stat_date)` |

## 六、数据库初始化与启动

### 6.1 初始化 SQL（按顺序执行）

全新数据库按以下顺序执行：

| 顺序 | 脚本 | 说明 |
|---|---|---|
| 1 | `script/sql/ry_vue.sql` | 框架基础表与初始数据 |
| 2 | `script/sql/ry_workflow.sql` | warm-flow 工作流表（`alarmRepair` 工单流程需要） |
| 3 | `ruoyi-modules/ruoyi-asset/asset.sql` | asset 模块整合脚本：9 张业务表 + 菜单/按钮 + 字典 + 演示租户/角色/用户 + 工单流程定义 |
| 4 | `script/sql/ry_job.sql` | 可选，使用 SnailJob 调度中心时才需要 |

> - `script/sql/tablechange/` 下的分散 SQL 已全部合并进 `asset.sql`，无需再逐个执行（该目录已加入 `.gitignore`，不会上传仓库）。
> - 演示账号：`admin`（平台超级管理员）、`hengyuan_admin`（租户管理员）、`hengyuan_ops`（运维工程师）、`jisu_admin`（租户管理员）、`jisu_viewer`（只读观察员），默认密码均为 **`admin123`**。
> - `asset.sql` 会重建 `sys_dept / sys_role / sys_user / sys_menu / sys_dict_*` 等演示数据，请在**新库**上执行。
> - `asset.sql` 中 `alarmRepair` 流程 `handle` 节点的 `permission_flag` 默认是 `admin` 的用户 ID（`1761100000000000001`），换环境后按实际用户 ID 调整。

---

### 6.2 所需中间件

| 组件 | 是否必需 | 默认连接 | 说明 |
|---|---|---|---|
| MySQL 8.x | 必需 | `127.0.0.1:3306/ry-vue` | 业务数据、工作流、台账/告警/工单/指标表 |
| Redis | 必需 | `127.0.0.1:6379` | 实时指标缓存（`asset:realtime:{sn}`）+ Sa-Token 登录态 |
| MQTT Broker（推荐 EMQX） | 必需（实时链路） | `127.0.0.1:1883` | 设备遥测接入；不启动则收不到 MQTT 上报 |
| SnailJob 调度中心 | 可选（定时任务必需） | `127.0.0.1:17888` | 调度实时落库/小时聚合/日聚合；不启用则聚合任务不会自动跑 |
| DeepSeek API Key | 可选 | — | 仅 AI 能耗诊断接口需要，不配置不影响其他功能 |

### 6.3 环境变量清单

敏感配置已全部改为 `${环境变量:默认值}` 占位符，支持两种注入方式（二选一）：

- **方式一（推荐本地开发）**：在 `ruoyi-admin/src/main/resources/application-local.yml` 中写入同名键值；该文件已被 `.gitignore` 忽略，不会提交到 GitHub，启动时通过 `spring.config.import: optional:classpath:application-local.yml` 自动加载。
- **方式二**：启动前设置系统环境变量 / IDE Run Configuration 的 Environment variables。

| 变量名 | 是否必须 | 用途 | 默认值 |
|---|---|---|---|
| `MYSQL_PASSWORD` | 是 | MySQL root 密码 | 空 |
| `REDIS_PASSWORD` | 否 | Redis 密码（prod 配置使用；本地 Redis 无密码可不设） | 空 |
| `MQTT_USERNAME` | 是 | MQTT 客户端用户名 | 空 |
| `MQTT_PASSWORD` | 是 | MQTT 客户端密码 | 空 |
| `SNAIL_JOB_TOKEN` | 启用 SnailJob 时必填 | SnailJob 接入令牌，需与 `ry_job.sql` 中 `sj_group_config.token` 一致 | 空 |
| `SNAIL_AI_TOKEN` | 否 | SnailAI 客户端令牌（`snail-ai.enabled=false` 时可不填） | 空 |
| `MONITOR_USERNAME` / `MONITOR_PASSWORD` | 否 | Spring Boot Admin 监控中心客户端账号 | 空 |
| `SA_TOKEN_JWT_SECRET` | 否 | Sa-Token JWT 密钥 | `abcdefghijklmnopqrstuvwxyz` |
| `SPRING_AI_OPENAI_API_KEY` | 否 | DeepSeek API Key（AI 能耗诊断） | 空 |
| `GITEE_CLIENT_ID` / `GITEE_CLIENT_SECRET` | 否 | Gitee 第三方登录 | 空 |
| `MAXKEY_CLIENT_SECRET` | 否 | MaxKey 单点登录 | 空 |

> `ruoyi-extend/ruoyi-snailjob-server` 同样从它自己的 `application-local.yml` 或环境变量读取 `MYSQL_PASSWORD`、`MONITOR_USERNAME`、`MONITOR_PASSWORD`。
> 仓库中不保存任何真实密码与 token；若使用容器/服务器部署，直接把上表变量传给进程环境即可。

### 6.4 编译打包

```powershell
mvn clean install -DskipTests -pl ruoyi-admin -am
```

### 6.5 启动

```powershell
$env:SPRING_AI_OPENAI_API_KEY = "sk-你的DeepSeek密钥"
java -jar ruoyi-admin/target/ruoyi-admin.jar --spring.profiles.active=dev
```

> - 若使用本地私有配置，把真实密码/token 写进 `application-local.yml` 即可，无需再手动 export 环境变量。
> - 若本机使用 Clash 等代理（fake-ip 模式），Java 需显式走代理，否则调 DeepSeek 会 SSL 握手失败：
>
> ```powershell
> java "-Dhttps.proxyHost=127.0.0.1" "-Dhttps.proxyPort=7897" -jar ruoyi-admin/target/ruoyi-admin.jar --spring.profiles.active=dev
> ```

后端默认端口 **8082**（以实际 `server.port` 为准）。

### 6.6 定时任务调度

三个 Job 已注册 `@JobExecutor`，需在 **SnailJob 控制台**创建任务并配置 cron：
- `realtimeFlushJob`：实时落库，如 `0/10 * * * * ?`（每 10 秒）
- `hourlyAggregateJob`：小时聚合，如 `0 */5 * * * ?`（每 5 分钟）
- `dailyArchiveJob`：日聚合 + 过期清理，如 `0 0 0 * * ?`（每天 0 点）

---

## 七、依赖工具启动与作用

本模块依赖以下外部工具/中间件，各有明确分工与启动方式。

### 7.1 MySQL —— 业务数据存储

- **作用**：存储所有持久化数据——设备台账、分组、固件、告警规则/记录、工单，以及指标明细（`asset_device_metrics`）、小时/日聚合表。
- **连接**：`localhost:3306/ry-vue`（`application-dev.yml` datasource）
- **启动**：
  ```powershell
  # 方式一：Windows 服务（若已安装）
  net start mysql
  # 方式二：本地 mysqld
  mysqld --console
  # 方式三：Docker
  docker run -d --name mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=你的密码 mysql:8
  ```
- **验证**：`mysql -uroot -p -e "SELECT 1"` 能连上即正常。

### 7.2 Redis —— 实时数据缓存

- **作用**：缓存设备实时指标（key 形如 `asset:realtime:{sn}`，见 `AssetRedisKeys`），由 `RealtimeFlushJob` 批量刷入明细表；同时承载 Sa-Token 登录态存储。
- **连接**：`localhost:6379`（无密码）
- **启动**：
  ```powershell
  # 方式一：本机 / WSL
  redis-server
  # 方式二：Docker
  docker run -d --name redis -p 6379:6379 redis
  ```
- **验证**：`redis-cli ping` 返回 `PONG`。

### 7.3 MQTT Broker —— 设备遥测接入

- **作用**：接收设备上报的遥测数据，`AssetDeviceMqttListener` 订阅后写入 Redis 实时缓存。**没有它，实时数据链路不工作。**
- **连接**：`127.0.0.1:1883`（`mqtt.client` 配置，mica-mqtt，协议 `mqtt_5`；用户名/密码来自 `MQTT_USERNAME` / `MQTT_PASSWORD`）
- **启动**（任选一个 broker）：
  ```powershell
  # EMQX（带 Web 控制台 18083）
  docker run -d --name emqx -p 1883:1883 -p 18083:18083 emqx/emqx
  # Mosquitto
  docker run -d --name mosquitto -p 1883:1883 eclipse-mosquitto
  ```
- **上报主题**：`asset/{sn}/report`（如 `asset/DEV001/report`，QoS 1），由 `AssetDeviceMqttListener` 订阅 `asset/+/report` 处理
- **上报 Payload（JSON）**：

  ```json
  {"sn":"DEV001","metrics":{"temperature":25.3,"power":120.5,"humidity":60}}
  ```

  - `sn`：设备 SN，需与 `asset_device.device_sn` 中已存在的设备一致（否则不会触发告警匹配）；
  - `metrics`：指标键值对，key 即指标名（同时作为 Redis HASH field 和 `asset_device_metrics.metric_name`）；`power` 指标用于 AI 能耗诊断；
  - 服务端写入 Redis HASH `asset:realtime:{sn}`（field 为各指标名 + `collect_time`，TTL 5 分钟），并同步做告警规则匹配。

- **快速测试（Mosquitto 客户端）**：

  ```bash
  mosquitto_pub -h 127.0.0.1 -p 1883 -u <MQTT_USERNAME> -P <MQTT_PASSWORD> \
    -t asset/DEV001/report \
    -m '{"sn":"DEV001","metrics":{"temperature":25.3,"power":120.5,"humidity":60}}'
  ```

  也可以走 HTTP 上报接口（走同一套缓存 + 告警匹配逻辑）：

  ```powershell
  Invoke-RestMethod -Uri "http://localhost:8082/asset/device/realtime/DEV001" -Method Post `
    -Headers $headers -ContentType "application/json" `
    -Body '{"temperature":25.3,"power":120.5,"humidity":60}'
  ```

- **验证**：
  - 后端启动日志无 `127.0.0.1:1883` 重连报错；
  - 执行 `redis-cli HGETALL asset:realtime:DEV001` 能看到指标值与 `collect_time`；
  - 设备存在且指标命中告警规则时，会生成告警记录（紧急告警自动生成 `alarmRepair` 工单）。
- **鉴权**：EMQX 默认允许匿名接入；若在 EMQX 控制台开启了认证，请创建用户名密码并与 `MQTT_USERNAME` / `MQTT_PASSWORD` 保持一致。

### 7.4 SnailJob 调度中心 —— 定时任务

- **作用**：调度三个 Job（`realtimeFlushJob` / `hourlyAggregateJob` / `dailyArchiveJob`）。**没有它，聚合任务不会自动执行。**
- **连接**：客户端连 `127.0.0.1:17888`（`snail-job.server` 配置）；接入令牌由 `SNAIL_JOB_TOKEN` 注入，需与 `script/sql/ry_job.sql` 中 `sj_group_config.token` 一致
- **启动**：可运行本仓库的 `ruoyi-extend/ruoyi-snailjob-server` 模块（默认端口 `8800`，context-path `/snail-job`），访问 `http://localhost:8800/snail-job`，默认账号 `admin / admin`（`ry-vue.sj_system_user`）；也可单独部署 SnailJob 服务端
- **配置任务**：进入「定时任务」菜单（不是「命名空间」菜单），使用命名空间 `dev`、组 `ruoyi_group`（需与 `snail-job.group` 一致），分别创建执行器名与代码 `@JobExecutor` 完全一致的三个任务：
  - `realtimeFlushJob`（实时落库，如 `0/10 * * * * ?`）
  - `hourlyAggregateJob`（小时聚合，如 `0 */5 * * * ?`）
  - `dailyArchiveJob`（日聚合 + 过期清理，如 `0 0 0 * * ?`）
- **验证**：后端日志无 gRPC `TRANSIENT_FAILURE` 重连；控制台能看到客户端节点在线、任务有执行记录。

### 7.5 Spring AI + DeepSeek —— AI 能耗诊断

- **作用**：`AssetEnergyDiagnosisServiceImpl` 注入 `ChatClient`，把设备近 7 天 power 数据喂给 DeepSeek，返回能耗诊断报告。
- **配置**：`spring.ai.openai.*`（base-url `api.deepseek.com`，model `deepseek-flash`）
- **密钥**：环境变量 `SPRING_AI_OPENAI_API_KEY`，启动前注入：
  ```powershell
  $env:SPRING_AI_OPENAI_API_KEY = "sk-xxx"
  ```
- **验证**：调 `/asset/energy/diagnose/{sn}` 返回模型文本即为通。

### 7.6 代理（Clash，可选）

- **作用**：本机使用 fake-ip 模式代理时，Java 直连 `api.deepseek.com` 会解析到 `198.18.0.153` 假 IP，导致 SSL 握手失败，需让 Java 走代理。
- **配置**：代理监听 `127.0.0.1:7897`
- **使用**：启动时加 JVM 参数：
  ```powershell
  java "-Dhttps.proxyHost=127.0.0.1" "-Dhttps.proxyPort=7897" -jar ruoyi-admin/target/ruoyi-admin.jar --spring.profiles.active=dev
  ```

### 依赖拓扑

```
MQTT Broker ──> AssetDeviceMqttListener ──> Redis ──> RealtimeFlushJob ──> MySQL(明细)
                                                                              │
SnailJob ──> HourlyAggregateJob / DailyArchiveJob ────────────────────────────┤(聚合)
                                                                              ▼
HTTP 请求 ──> AssetEnergyDiagnosisController ──> ChatClient ──> DeepSeek ──> 诊断文本
```

---

## 八、测试指南

### 测试前准备

1. 按顺序执行初始化 SQL：`script/sql/ry_vue.sql` → `script/sql/ry_workflow.sql` → `ruoyi-modules/ruoyi-asset/asset.sql`（启用 SnailJob 再执行 `script/sql/ry_job.sql`）
2. 启动 MySQL、Redis、EMQX；需要聚合/落库定时任务时启动 SnailJob 服务端并创建三个任务
3. 关闭验证码与接口加密（测试环境）：
   - `application.yml` → `captcha.enable: false`
   - `application.yml` → `api-decrypt.enabled: false`
3. 准备测试设备数据（`asset_device` 表）

### 登录拿 token

```powershell
$body = '{"clientId":"e5cd7e4891bf95d1d19206ce24a7b32e","grantType":"password","username":"admin","password":"admin123"}'
$login = Invoke-RestMethod -Uri "http://localhost:8082/auth/login" -Method Post -ContentType "application/json; charset=utf-8" -Body $body
$token = $login.data.access_token
```

### 调用业务接口（必带两个头）

```powershell
$headers = @{
  Authorization = "Bearer $token"
  clientid = "e5cd7e4891bf95d1d19206ce24a7b32e"   # 必须与 token 匹配
}
```

> 为什么必须带 `clientid` 头：`SecurityConfig` 会校验 `header/param` 里的 `clientid` 与 token 里编码的 `clientid` 是否一致，不一致抛「客户端ID与Token不匹配」。

### 测试矩阵

| 测试项 | 接口/方式 | 期望结果 |
|---|---|---|
| 设备台账 CRUD | `GET /asset/device/list` 等 | 返回分页数据 |
| 告警规则/工单 | `GET /asset/alarmRule/list`、`GET /asset/workOrder/list` 等 | 返回数据 |
| 告警→工单闭环 | MQTT 上报超阈值数据 → 工单待办 `completeTask` | 生成告警与工单；审批完成后工单 finish、告警已处理、设备状态恢复在线 |
| AI 能耗诊断 | `GET /asset/energy/diagnose/{sn}` | 返回 DeepSeek 诊断报告 |
| 实时落库 | 查 `asset_device_metrics` | 定时任务后有明细行 |
| 小时聚合 | 查 `asset_device_metrics_hour` | 聚合后有条目 |
| 日聚合 | 查 `asset_device_metrics_day` | 聚合后有条目 |

### AI 诊断接口完整示例

```powershell
$resp = Invoke-RestMethod -Uri "http://localhost:8082/asset/energy/diagnose/SN-TEST-001" `
  -Headers $headers -TimeoutSec 180
$resp.data   # DeepSeek 返回的诊断文本
```

- 设备**有** power 数据 → 返回能耗异常分析 + 节能建议
- 设备**无** power 数据 → 返回「近 7 天无能耗采集数据」的数据缺失型分析（链路仍为 200）

### 常见故障排查

| 现象 | 根因 | 解决 |
|---|---|---|
| 登录返回 403「没有访问权限」 | 接口加密开启（`api-decrypt.enabled=true`），明文 body 被 `CryptoFilter` 拦截 | 关掉 `api-decrypt.enabled` 或用 RSA+AES 加密请求体 |
| 登录返回 401「登录状态异常」 | `clientid` 头缺失或与 token 不匹配 | 请求头补 `clientid` |
| 调 DeepSeek 报 SSL 握手失败 | 代理 fake-ip（`198.18.0.153`），Java 直连假 IP | 启动加 `-Dhttps.proxyHost/-Dhttps.proxyPort` |
| 编译 `Error assembling JAR` 或 jar 只有 46KB | MapStruct 增量编译竞态（IDE 索引锁定 target） | `clean` 后重新构建 |

---

## 九、配置说明

敏感配置不再写死在 `application*.yml` 中，全部通过 `${环境变量:默认值}` 注入（完整变量见 [6.3 环境变量清单](#63-环境变量清单)）。本地开发将真实值放在被 `.gitignore` 忽略的 `application-local.yml` 中即可，应用启动时自动加载；部署时可以通过容器/服务器环境变量注入。

`application.yml` 关键配置：

```yaml
spring:
  config:
    # 本地私有配置（数据库/Redis/MQTT/token 等），不存在时自动跳过
    import: optional:classpath:application-local.yml
  ai:
    openai:
      api-key: ${SPRING_AI_OPENAI_API_KEY:}   # 密钥走环境变量/本地私有配置，不落仓库
      base-url: https://api.deepseek.com       # DeepSeek OpenAI 兼容地址
      chat:
        model: deepseek-flash
        temperature: 0.7

mqtt.client:
  ip: 127.0.0.1
  port: 1883
  username: ${MQTT_USERNAME:}
  password: ${MQTT_PASSWORD:}

sa-token:
  jwt-secret-key: ${SA_TOKEN_JWT_SECRET:abcdefghijklmnopqrstuvwxyz}
```

> Spring AI 2.0 的配置键已从 `chat.options.*` 迁移到 `chat.*`；`reasoning-effort` 参数已移除，避免偶发空结果。

---

## 十、注意事项

1. **MySQL 保留字 `count`**：实体用 `@TableField("`count`")` 映射 `sampleCount`；自定义 XML SQL 里也要手动加反引号（`` `count` ``），框架不会自动加。
2. **多租户**：本项目未注册 `TenantLineInnerInterceptor`，`tenant_id` 不自动注入，聚合 SQL 需显式 `GROUP BY tenant_id`。
3. **聚合幂等**：小时/日聚合都是「先删窗口旧数据 → 再 `insertBatch`」，重复执行不产生脏数据；唯一键兜底防并发重复插入。
4. **温度建议**：诊断场景若要求更稳定输出，可将 `temperature` 调为 `0.3`。
5. **安全回滚**：测试环境临时关闭的验证码（`captcha.enable`）与接口加密（`api-decrypt.enabled`），上线前需恢复为 `true`。
6. **代理**：DeepSeek 访问依赖网络可达；fake-ip 代理环境下需给 Java 显式配置 `-Dhttps.proxyHost/-Dhttps.proxyPort`。
7. **工单流程办理人**：`alarmRepair` 流程 `handle` 节点的 `permission_flag` 保存的是办理人用户 ID（不是角色/菜单标识）；换环境后需按实际用户 ID 调整该字段，否则工单能生成但对应人员看不到待办。

---

## 十一、文件索引

- 聚合核心实现：`service/impl/AssetDeviceMetricsAggregateServiceImpl.java`
- AI 诊断实现：`service/impl/AssetEnergyDiagnosisServiceImpl.java`
- 定时任务：`job/RealtimeFlushJob.java`、`job/HourlyAggregateJob.java`、`job/DailyArchiveJob.java`
- 聚合 SQL：`resources/mapper/asset/AssetDeviceMetricsHourMapper.xml`、`AssetDeviceMetricsDayMapper.xml`
