# Asset 资产管理模块 · 测试手册

> 面向「设备资产 + 能耗」全生命周期模块（`ruoyi-asset`）的**自测手册**。
> 覆盖：设备台账 / 设备分组 / 固件管理 / 告警规则 / 告警记录 / 工单 / AI 能耗诊断，以及
> MQTT 上报 → Redis → 明细落库 → 小时/日聚合 → AI 诊断 的完整业务链路。
>
> 所有示例基于 **PowerShell 5**，后端默认端口 **8082**。

---

## 目录

1. [前置准备](#1-前置准备)
2. [环境与账号速查](#2-环境与账号速查)
3. [接口总览](#3-接口总览)
4. [公共变量与登录](#4-公共变量与登录)
5. [接口测试（分模块）](#5-接口测试分模块)
6. [端到端业务链路验证](#6-端到端业务链路验证)
7. [数据库与 Redis 验证](#7-数据库与-redis-验证)
8. [权限核对与已知问题](#8-权限核对与已知问题)
9. [常见问题排查](#9-常见问题排查)

---

## 1. 前置准备

### 1.1 依赖中间件

| 中间件              | 地址                               | 说明                                          |
| ------------------- | ---------------------------------- | --------------------------------------------- |
| MySQL               | `localhost:3306` / 库 `ry-vue` | 账号 `root`，密码见 `application-dev.yml` |
| Redis               | `localhost:6379`（无密码）       | 实时缓存 + Sa-Token 登录态                    |
| MQTT Broker（EMQX） | `127.0.0.1:1883`                 | 设备遥测接入，测实时链路必开                  |
| SnailJob 调度中心   | `127.0.0.1:17888`                | 测聚合任务必开                                |
| DeepSeek API        | `https://api.deepseek.com`       | 测 AI 诊断必配 Key                            |

### 1.2 测试环境必须临时改的开关

打开 `ruoyi-admin/src/main/resources/application.yml`，把以下两项临时改为 `false`（**上线前恢复 `true`**）：

```yaml
captcha:
  enable: false          # 关闭登录验证码

api-decrypt:
  enabled: false         # 关闭接口加解密
```

> 若 `api-decrypt.enabled` 保持 `true`，明文请求体会被 `CryptoFilter` 拦截，登录直接返回 403「没有访问权限」。

### 1.3 数据准备

执行 `script/sql/` 下的建表/菜单 SQL（按顺序）：

```
asset_monitor_init.sql          # 设备/分组/固件/告警/指标表 + 基础菜单 + 字典
asset-alarm-rule.sql            # 告警规则表 + 告警中心菜单
asset-work-order.sql            # 工单表
asset-work-order-flow.sql       # alarmRepair 工单流程定义（warm-flow）
asset-metrics-aggregate.sql     # 小时/日聚合表
asset-energy-diagnosis.sql      # 能耗诊断菜单
```

---

## 2. 环境与账号速查

| 项         | 值                                                    |
| ---------- | ----------------------------------------------------- |
| 后端地址   | `http://localhost:8082`                             |
| 登录接口   | `POST /auth/login`                                  |
| 默认账号   | `admin` / `admin123`（超级管理员，绕过接口鉴权）  |
| 测试角色   | `1761300000000000003`（本部门及以下，需已关联菜单） |
| 客户端 ID  | `e5cd7e4891bf95d1d19206ce24a7b32e`                  |
| token 头名 | `Authorization`（值 `Bearer <token>`）            |
| 客户端头名 | `clientid`（值必须与登录时一致）                    |

### 字典编码对照（新增/修改传编码，不是中文）

| 字典类型                         | 编码 → 标签                               |
| -------------------------------- | ------------------------------------------ |
| `asset_device_type` 设备类型   | `1`传感器 `2`网关 `3`PLC `4`摄像头 |
| `asset_device_status` 设备状态 | `0`离线 `1`在线 `2`告警              |
| `asset_group_type` 分组类型    | `factory`工厂 `area`区域 `line`产线  |
| `alarm_level` 告警级别         | `1`提示 `2`一般 `3`严重 `4`紧急    |

---

## 3. 接口总览

| 模块     | 前缀                   | 接口                                                                    | 权限标识                     |
| -------- | ---------------------- | ----------------------------------------------------------------------- | ---------------------------- |
| 设备台账 | `/asset/device`      | list / export / getInfo / realtime查 / realtime报 / add / edit / remove | `asset:device:*`           |
| 设备分组 | `/asset/deviceGroup` | list / getInfo / add / edit / remove                                    | `asset:deviceGroup:*` ⚠️ |
| 固件管理 | `/asset/firmware`    | list / export / getInfo / add / edit / remove                           | `asset:firmware:*`         |
| 告警规则 | `/asset/alarmRule`   | list / export / getInfo / add / edit / remove                           | `asset:alarmRule:*`        |
| 告警记录 | `/asset/alarm`       | list / export / getInfo / handle / ignore                               | `asset:alarm:*`            |
| 工单     | `/asset/workOrder`   | list / export / getInfo（只读）                                         | `asset:approval:*` ⚠️    |
| 能耗诊断 | `/asset/energy`      | diagnose                                                                | `asset:energy:diagnose`    |

> ⚠️ 标记见「[8. 权限核对与已知问题](#8-权限核对与已知问题)」。

---

## 4. 公共变量与登录

```powershell
$base = "http://localhost:8082"
$clientId = "e5cd7e4891bf95d1d19206ce24a7b32e"

# 登录
$body = @{
  clientId  = $clientId
  grantType = "password"
  username  = "admin"
  password  = "admin123"
} | ConvertTo-Json

$login = Invoke-RestMethod -Uri "$base/auth/login" -Method Post `
  -ContentType "application/json; charset=utf-8" -Body $body
$token = $login.data.access_token

# 后续请求统一头（两个头缺一不可）
$headers = @{
  Authorization = "Bearer $token"
  clientid      = $clientId
}
```

> `clientid` 头必须与 token 内编码的 `clientId` 一致，否则抛「客户端ID与Token不匹配」。

---

## 5. 接口测试（分模块）

### 5.1 设备台账 `/asset/device`

| 方法   | 路径                                  | 权限                    | 说明               |
| ------ | ------------------------------------- | ----------------------- | ------------------ |
| GET    | `/asset/device/list`                | `asset:device:list`   | 分页查询           |
| POST   | `/asset/device/export`              | `asset:device:export` | 导出 Excel         |
| GET    | `/asset/device/{deviceId}`          | `asset:device:query`  | 详情               |
| GET    | `/asset/device/realtime/{deviceSn}` | `asset:device:query`  | 查实时数据(Redis)  |
| POST   | `/asset/device/realtime/{deviceSn}` | `asset:device:edit`   | 上报实时数据       |
| POST   | `/asset/device`                     | `asset:device:add`    | 新增               |
| PUT    | `/asset/device`                     | `asset:device:edit`   | 修改               |
| DELETE | `/asset/device/{deviceIds}`         | `asset:device:remove` | 删除(逗号分隔多ID) |

**新增设备**（必填：deviceSn / deviceName / deviceType，deviceType 传字典编码）：

```powershell
$device = @{
  deviceSn   = "DEV-TEST-001"
  deviceName = "测试温湿度传感器"
  deviceType = "1"            # 1=传感器
  groupId    = $null
  location   = "一号厂房A区"
  ipAddress  = "192.168.1.10"
} | ConvertTo-Json

Invoke-RestMethod -Uri "$base/asset/device" -Method Post `
  -Headers $headers -ContentType "application/json" -Body $device
```

**分页查询 + 条件过滤**：

```powershell
# 按设备SN模糊查询，第1页，每页10条
Invoke-RestMethod -Uri "$base/asset/device/list?deviceSn=DEV&pageNum=1&pageSize=10" `
  -Method Get -Headers $headers
```

**修改设备**（必带 deviceId，改状态为在线=1）：

```powershell
$edit = @{ deviceId = 1760000000000000001; deviceSn = "DEV-TEST-001"; deviceName = "改名后的设备"; deviceType = "1"; status = "1" } | ConvertTo-Json
Invoke-RestMethod -Uri "$base/asset/device" -Method Put -Headers $headers -ContentType "application/json" -Body $edit
```

**删除设备**（逗号分隔多个 ID）：

```powershell
Invoke-RestMethod -Uri "$base/asset/device/1760000000000000001,1760000000000000002" `
  -Method Delete -Headers $headers
```

**导出 Excel**（POST，返回文件流，需写文件）：

```powershell
Invoke-WebRequest -Uri "$base/asset/device/export" -Method Post -Headers $headers `
  -OutFile "$env:TEMP\device.xlsx"
```

---

### 5.2 设备分组 `/asset/deviceGroup`

| 方法   | 路径                              | 权限                         | 说明       |
| ------ | --------------------------------- | ---------------------------- | ---------- |
| GET    | `/asset/deviceGroup/list`       | `asset:deviceGroup:list`   | 分组树列表 |
| GET    | `/asset/deviceGroup/{groupId}`  | `asset:deviceGroup:query`  | 详情       |
| POST   | `/asset/deviceGroup`            | `asset:deviceGroup:add`    | 新增       |
| PUT    | `/asset/deviceGroup`            | `asset:deviceGroup:edit`   | 修改       |
| DELETE | `/asset/deviceGroup/{groupIds}` | `asset:deviceGroup:remove` | 删除       |

**新增分组**（groupType 传编码：factory/area/line）：

```powershell
$group = @{ parentId = 0; groupName = "一号厂房"; groupType = "factory"; orderNum = 1 } | ConvertTo-Json
Invoke-RestMethod -Uri "$base/asset/deviceGroup" -Method Post -Headers $headers -ContentType "application/json" -Body $group
```

**查询分组树**：

```powershell
Invoke-RestMethod -Uri "$base/asset/deviceGroup/list" -Method Get -Headers $headers
```

---

### 5.3 固件管理 `/asset/firmware`

| 方法   | 路径                              | 权限                      | 说明 |
| ------ | --------------------------------- | ------------------------- | ---- |
| GET    | `/asset/firmware/list`          | `asset:firmware:list`   | 分页 |
| POST   | `/asset/firmware/export`        | `asset:firmware:export` | 导出 |
| GET    | `/asset/firmware/{firmwareId}`  | `asset:firmware:query`  | 详情 |
| POST   | `/asset/firmware`               | `asset:firmware:add`    | 新增 |
| PUT    | `/asset/firmware`               | `asset:firmware:edit`   | 修改 |
| DELETE | `/asset/firmware/{firmwareIds}` | `asset:firmware:remove` | 删除 |

**新增固件**（firmwareVersion / deviceType 必填）：

```powershell
$fw = @{ firmwareVersion = "v2.1.0"; deviceType = "1"; fileUrl = "https://oss/fw_v2.1.0.bin"; releaseNotes = "修复上报间隔" } | ConvertTo-Json
Invoke-RestMethod -Uri "$base/asset/firmware" -Method Post -Headers $headers -ContentType "application/json" -Body $fw
```

---

### 5.4 告警规则 `/asset/alarmRule`

| 方法   | 路径                           | 权限                       | 说明 |
| ------ | ------------------------------ | -------------------------- | ---- |
| GET    | `/asset/alarmRule/list`      | `asset:alarmRule:list`   | 分页 |
| POST   | `/asset/alarmRule/export`    | `asset:alarmRule:export` | 导出 |
| GET    | `/asset/alarmRule/{ruleId}`  | `asset:alarmRule:query`  | 详情 |
| POST   | `/asset/alarmRule`           | `asset:alarmRule:add`    | 新增 |
| PUT    | `/asset/alarmRule`           | `asset:alarmRule:edit`   | 修改 |
| DELETE | `/asset/alarmRule/{ruleIds}` | `asset:alarmRule:remove` | 删除 |

**字段说明**：

- `metricName`：指标名，如 `temperature` / `power` / `humidity`
- `operator`：比较符，`gt`(>) `ge`(≥) `lt`(<) `le`(≤) `eq`(=)
- `threshold`：数值阈值
- `alarmLevel`：告警级别编码 `1`~`4`（`4`=紧急，命中会自动升级工单）
- `alarmType`：告警类型编码，如 `temperature_high` / `power_overload`
- `deviceType`：适用设备类型编码，空 = 全部
- `enabled`：`1`启用 / `0`停用

**新增一条「温度 > 80 → 紧急告警」规则**：

```powershell
$rule = @{
  ruleName   = "温度超高紧急告警"
  deviceType = ""               # 空=全部设备
  metricName = "temperature"
  operator   = "gt"
  threshold  = 80
  alarmLevel = "4"              # 4=紧急，会触发升级工单
  alarmType  = "temperature_high"
  enabled    = "1"
} | ConvertTo-Json

Invoke-RestMethod -Uri "$base/asset/alarmRule" -Method Post -Headers $headers -ContentType "application/json" -Body $rule
```

---

### 5.5 告警记录 `/asset/alarm`

| 方法 | 路径                              | 权限                   | 说明     |
| ---- | --------------------------------- | ---------------------- | -------- |
| GET  | `/asset/alarm/list`             | `asset:alarm:list`   | 分页     |
| POST | `/asset/alarm/export`           | `asset:alarm:export` | 导出     |
| GET  | `/asset/alarm/{alarmId}`        | `asset:alarm:query`  | 详情     |
| PUT  | `/asset/alarm/handle/{alarmId}` | `asset:alarm:edit`   | 处理告警 |
| PUT  | `/asset/alarm/ignore/{alarmId}` | `asset:alarm:edit`   | 忽略告警 |

**查询告警列表**（支持 status / deviceSn / beginTime / endTime 过滤）：

```powershell
Invoke-RestMethod -Uri "$base/asset/alarm/list?status=0&pageNum=1&pageSize=10" `
  -Method Get -Headers $headers
```

**处理告警**（可带 remark）：

```powershell
Invoke-RestMethod -Uri "$base/asset/alarm/handle/1760000000000000100?remark=已现场处理" `
  -Method Put -Headers $headers
```

**忽略告警**：

```powershell
Invoke-RestMethod -Uri "$base/asset/alarm/ignore/1760000000000000100?remark=误报" `
  -Method Put -Headers $headers
```

> 告警状态：`0`未处理 `1`处理中 `2`已处理 `3`已忽略。

---

### 5.6 工单 `/asset/workOrder`（只读）

| 方法 | 路径                               | 权限                      | 说明 |
| ---- | ---------------------------------- | ------------------------- | ---- |
| GET  | `/asset/workOrder/list`          | `asset:approval:list`   | 分页 |
| POST | `/asset/workOrder/export`        | `asset:approval:export` | 导出 |
| GET  | `/asset/workOrder/{workOrderId}` | `asset:approval:query`  | 详情 |

> 工单由「紧急(4)告警」自动升级生成，**无手动增删改接口**。

```powershell
Invoke-RestMethod -Uri "$base/asset/workOrder/list?pageNum=1&pageSize=10" -Method Get -Headers $headers
```

---

### 5.7 AI 能耗诊断 `/asset/energy`

| 方法 | 路径                                  | 权限                      | 说明                     |
| ---- | ------------------------------------- | ------------------------- | ------------------------ |
| GET  | `/asset/energy/diagnose/{deviceSn}` | `asset:energy:diagnose` | 近7天 power 数据 AI 诊断 |

```powershell
# 耗时长（大模型调用），TimeoutSec 调大
$resp = Invoke-RestMethod -Uri "$base/asset/energy/diagnose/DEV-TEST-001" `
  -Headers $headers -TimeoutSec 180
$resp.data    # DeepSeek 返回的诊断文本
```

- 设备**有** power 明细 → 返回能耗异常分析 + 节能建议
- 设备**无** power 明细 → 返回「近 7 天无能耗采集数据」提示（链路仍 200，不代表异常）
- 接口有 IP 限流：60 秒内 10 次

---

## 6. 端到端业务链路验证

按顺序验证一条完整闭环：**设备接入 → 实时缓存 → 告警 → 工单 → 落库 → 聚合 → AI 诊断**。

### 6.1 方式 A：MQTT 上报（贴近真实）

启动 EMQX 后，向主题 `asset/{deviceSn}/report` 发布一条 JSON 消息（可用 EMQX 控制台 / `mqttx` / mosquitto_pub）：

```json
{"sn":"DEV-TEST-001","metrics":{"temperature":88.5,"power":120.3,"humidity":55}}
```

后端 `AssetDeviceMqttListener` 收到后会：写 Redis 实时缓存 + 异步触发告警匹配。

### 6.2 方式 B：HTTP 手动上报（无 MQTT 时的验证入口）

```powershell
$metrics = @{ temperature = 88.5; power = 120.3; humidity = 55 } | ConvertTo-Json
Invoke-RestMethod -Uri "$base/asset/device/realtime/DEV-TEST-001" -Method Post `
  -Headers $headers -ContentType "application/json" -Body $metrics
```

### 6.3 查实时数据（验证 Redis 写入）

```powershell
Invoke-RestMethod -Uri "$base/asset/device/realtime/DEV-TEST-001" -Method Get -Headers $headers
```

预期：返回 `temperature=88.5`、`power=120.3`、`humidity=55` 以及自动写入的 `collect_time`。

### 6.4 验证告警触发

前置：`6.1/6.2` 已配置并启用了「温度 > 80」规则。

- 若 `alarmLevel=4`（紧急）：`asset_alarm` 新增告警 + `asset_work_order` 自动生成工单 + 设备状态被置为 `2`（告警）
- 若 `alarmLevel<4`：仅新增告警，不生成工单
- 去重：同一设备同一指标 5 分钟窗口内只告警一次

### 6.5 验证定时任务（需 SnailJob 已启动并配置 cron）

| Job                    | 作用                                                    | 验证             |
| ---------------------- | ------------------------------------------------------- | ---------------- |
| `realtimeFlushJob`   | Redis → `asset_device_metrics` 明细                  | 明细表出现新行   |
| `hourlyAggregateJob` | 明细 → `asset_device_metrics_hour`                   | 小时表出现聚合行 |
| `dailyArchiveJob`    | 小时表 → `asset_device_metrics_day` + 清理30天前明细 | 日表出现聚合行   |

### 6.6 验证 AI 诊断

```powershell
Invoke-RestMethod -Uri "$base/asset/energy/diagnose/DEV-TEST-001" -Headers $headers -TimeoutSec 180
```

---

## 7. 数据库与 Redis 验证

### 7.1 Redis

```powershell
redis-cli HGETALL asset:realtime:DEV-TEST-001
# 预期返回 temperature/power/humidity/collect_time 字段
```

### 7.2 MySQL

```sql
-- 设备台账
SELECT device_id, device_sn, device_name, device_type, status FROM asset_device WHERE device_sn='DEV-TEST-001';

-- 告警记录
SELECT alarm_id, device_id, alarm_type, alarm_level, alarm_value, threshold, status
FROM asset_alarm ORDER BY alarm_id DESC LIMIT 10;

-- 工单（紧急告警自动生成）
SELECT work_order_id, device_id, alarm_id, title, status, instance_id
FROM asset_work_order ORDER BY work_order_id DESC LIMIT 10;

-- 指标明细（落库后）
SELECT * FROM asset_device_metrics ORDER BY collect_time DESC LIMIT 20;

-- 小时/日聚合（聚合任务后）
SELECT * FROM asset_device_metrics_hour ORDER BY stat_time DESC LIMIT 20;
SELECT * FROM asset_device_metrics_day  ORDER BY stat_date DESC LIMIT 20;
```

---

## 8. 权限核对

以下为**代码 `@SaCheckPermission` 与菜单 SQL `sys_menu.perms` 的对照结果**（已用普通角色 `hengyuan_ops / admin123` 实测）：
Controller 与菜单权限标识**完全一致**，不存在此前记录的不一致问题。

| 模块     | Controller 权限标识                                          | 菜单 SQL 权限标识                                            | 是否一致 |
| -------- | ------------------------------------------------------------ | ------------------------------------------------------------ | -------- |
| 设备台账 | `asset:device:*`                                             | `asset:device:*`                                             | ✅       |
| 固件管理 | `asset:firmware:*`                                           | `asset:firmware:*`                                           | ✅       |
| 告警规则 | `asset:alarmRule:*`                                          | `asset:alarmRule:*`                                          | ✅       |
| 告警记录 | `asset:alarm:*`                                              | `asset:alarm:*`                                              | ✅       |
| 能耗诊断 | `asset:energy:diagnose`                                      | `asset:energy:diagnose`                                      | ✅       |
| 设备分组 | `asset:group:*`                                              | `asset:group:*`                                              | ✅       |
| 工单     | `asset:approval:list` + `workorder:approval:query/export`    | `asset:approval:list` + `workorder:approval:query/export`    | ✅       |

> 注意：普通角色访问 `/asset/workOrder/*` 需要同时拥有「工单审批」菜单（`asset:approval:list`）及查询/导出按钮权限，
> 否则返回 403；给角色授权后再调用即可正常返回。超级管理员 `admin` 绕过后端鉴权，不受影响。

---

## 9. 常见问题排查

| 现象                     | 根因                                              | 解决                                                          |
| ------------------------ | ------------------------------------------------- | ------------------------------------------------------------- |
| 登录 403「没有访问权限」 | `api-decrypt.enabled=true` 拦截明文             | 临时关闭接口加密                                              |
| 登录需要验证码           | `captcha.enable=true`                           | 临时关闭验证码                                                |
| 登录 401「登录状态异常」 | 缺 `clientid` 头或与 token 不匹配               | 请求头补 `clientid`                                         |
| 调业务接口 401/403       | token 过期 / 权限标识缺失                         | 重新登录；确认角色已关联菜单（见第 8 节）                     |
| 调 DeepSeek SSL 握手失败 | Clash fake-ip 把 `api.deepseek.com` 解析成假 IP | 启动加 `-Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897` |
| 实时数据查不到           | MQTT 未上报 / 数据 5 分钟过期                     | 确认 EMQX 已启动且已上报；重新上报                            |
| 聚合表无数据             | SnailJob 未启动或未配置 cron                      | 启动 SnailJob，控制台为三个 Job 配置 cron                     |
| 编译 jar 只有几十 KB     | MapStruct 增量编译竞态                            | `mvn clean` 后重新构建                                      |
