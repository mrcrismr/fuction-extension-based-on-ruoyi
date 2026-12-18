 

# 简历项目素材 · 设备资产与能耗管理平台

> 本文件是该项目可写进简历的「润色后话术」，按模块拆分，可直接复制到简历系统。
> 每一处技术点都对应真实代码，面试被追问时能答得上来；诚实边界见文末第 5 节。

---

## 一、项目一句话定位（三档可选）

- **极简版**：基于 RuoYi-Vue-Plus 二次开发的工业物联网设备资产与能耗管理平台。
- **标准版**：覆盖设备接入、实时数据采集、指标聚合、告警处置、工单流转到 AI 能耗诊断全链路的设备资产与能耗管理平台。
- **强调亮点版**：面向工业物联网场景，落地「设备 MQTT 上报 → Redis 实时缓存 → 时序明细落库 → 小时/日聚合 → AI 能耗诊断」的数据闭环，以及「实时数据匹配告警规则 → 生成告警 → 紧急告警自动升级工单」的处置闭环。

---

## 二、简历项目经历板块（可直接整体复制）

### 项目名称

**设备资产与能耗管理平台（工业物联网 / IIoT）**　|　后端开发　|　20XX.XX – 20XX.XX

### 技术栈

```
Java 21 · Spring Boot 4.x · MyBatis-Plus · Sa-Token 
MySQL · Redis(Redisson) · MQTT(mica-mqtt) · SnailJob · Warm-Flow 工作流
Spring AI 2.0(OpenAI 兼容 / DeepSeek)
```

### 项目描述

面向工厂设备资产与能耗场景，构建从「设备 MQTT 上报 → Redis 实时缓存 → 时序明细落库 → 小时/日聚合 → AI 能耗诊断」的数据闭环，以及「实时数据匹配告警规则 → 生成告警 → 紧急告警自动升级工单」的处置闭环，支撑设备的可观测、可告警、可诊断。

### 主要工作 / 个人亮点

1. **设计设备实时数据接入链路**：基于 mica-mqtt 订阅 `asset/+/report` 主题接入设备遥测，写入 Redis HASH 实时缓存，并利用 5 分钟 TTL 实现心跳超时离线判定；再通过 SnailJob 定时任务将 Redis 数据批量落库为时序明细，解耦数据接入与持久化，避免高频上报直接打库。
2. **实现可配置的告警规则引擎**：支持 `gt/ge/lt/le/eq` 多比较符与四级告警，设备上报后异步触发规则匹配；命中后用 Redis `setIfAbsent` 做 5 分钟窗口幂等去重，避免持续超标重复告警；紧急级告警自动调用 Warm-Flow 工作流升级为工单，审批完成后自动回写工单、告警与设备状态，打通「告警 → 处置」闭环。期间定位并修复了异步告警线程无 Sa-Token 登录上下文、工作流任务权限校验抛异常导致工单事务整体回滚的问题。
3. **搭建时序数据冷热分层与聚合**：设计明细（热）→ 小时/日聚合（温）→ 30 天过期清理（冷）的三层存储；聚合采用「先删窗口旧数据再批量写 + 唯一键兜底」保证覆盖写幂等；日聚合用 `SUM(avg×count)/SUM(count)` 加权平均还原，规避直接 `AVG(avg)` 的统计误差。
4. **接入大模型实现能耗智能诊断**：基于 Spring AI `ChatClient` 调用 DeepSeek，将设备近 7 天 power 数据按天聚合压缩成文本喂给模型，控制 token 成本；接口加 IP 维度限流（60 秒 10 次）防止成本失控，返回能耗异常分析与节能建议。
5. **处理多租户与软删除的工程细节**：`del_flag` 采用 `Long` 型 + `@TableLogic`，以主键值作为删除标记，解决软删除与唯一索引冲突；`tenant_id` 由拦截器在 SQL 层自动注入、实体零感知，保证多租户数据隔离与行级数据权限。
6. **统一代码规范与转换链路**：用 MapStruct `@AutoMapper` + `MapstructUtils` 完成 Entity/BO/VO 转换，禁止手写 BeanUtils；字段翻译走 `@Translation` 注解避免多表 JOIN；接口统一返回 `R<PageResult<T>>`，导出统一走 `ExcelBuilder`。

---

## 三、可量化成果话术（按实际填，勿编造数字）

以下括号内是**建议补充方向**，请用你真实跑出来的数据替换，没有就删掉，不要硬编：

- 告警链路：设备上报后串联规则匹配、去重、告警落库与紧急告警自动发起工单；去重窗口内重复上报仅触发 1 次告警（已实测）。
- 数据接入：实时数据写 Redis 后由定时任务批量落库，并按「设备 + 采集时间」幂等跳过已落库快照，避免重复写（已实测）。
- 聚合：小时/日聚合通过「覆盖写 + 唯一键」保证重复执行不产生脏数据，支持 [X] 台设备 / [X] 条明细规模的聚合。
- 成本控制：AI 诊断通过按天压缩 + IP 限流，将单次诊断 token 控制在 [X] 以内；本机实测单次返回约 2200 字、耗时约 13 秒。

---

## 四、面试追问预案（每个亮点对应的「为什么 / 怎么做」）

| 亮点      | 可能的追问                             | 回答要点                                                                                         |
| --------- | -------------------------------------- | ------------------------------------------------------------------------------------------------ |
| MQTT 接入 | 为什么用 Redis 而不是直接写库？        | 高频遥测直接打库会放大连接与写入压力；先写 Redis 解耦，再批量落库，同时借 TTL 做心跳离线判定     |
| 幂等去重  | 为什么用 `setIfAbsent`？窗口怎么定？ | 原子保证同一设备同一指标在窗口内只告警一次；5 分钟窗口平衡了告警及时性与刷屏问题                 |
| 冷热分层  | 为什么分三层？聚合表怎么设计？         | 明细 append-only 但量大会膨胀；小时/日聚合表用 `device_id + metric_name + 时间` 唯一键兜底幂等 |
| 聚合幂等  | 为什么「先删后写」？                   | 覆盖写保证任务重复执行结果一致；唯一键是数据库层兜底，防止并发重复插入                           |
| 加权平均  | 为什么不直接 `AVG(avg_value)`？      | 每小时采样次数不同，直接平均会把低采样时段的权重放大，需用 `SUM(avg×count)/SUM(count)`        |
| AI 诊断   | 怎么控制成本？模型返回异常怎么办？     | 按天聚合压缩 token；IP 限流兜底；无数据时返回明确的「数据缺失」提示而非报错                      |
| 多租户    | 软删除和唯一索引怎么冲突？怎么解？     | 逻辑删除的行仍占唯一值导致重插失败，改用主键值作删除标记，删除后原唯一值可复用                   |
| 权限控制  | 鉴权怎么做的？                         | Sa-Token `@SaCheckPermission` 接口级鉴权，权限标识与菜单 SQL `perms` 对齐                    |
| 异步与鉴权 | 告警是异步线程发起的，为什么工单会发起失败？ | warm-flow 生成首节点待办时会做任务读取权限校验，异步线程无登录态抛 `SaTokenContextException` 导致整个工单事务回滚；在权限校验入口识别无登录上下文直接放行，系统内部调用才能跑通 |
| 工单闭环  | 审批怎么回写业务状态？                 | 流程节点 `permission_flag` 存办理人用户 ID，warm-flow 解析后写 `flow_user`；待办按 `processed_by` 查询；`completeTask` 触发监听器回写工单 finish、告警已处理、设备状态恢复在线 |

---

## 五、诚实边界（写简历前先自查）

写进简历没问题，但面试前请务必确认以下几点，避免被追问穿帮：

- ✅ **后端代码完整、两条端到端链路均已实测通过**：MQTT/HTTP 上报 → Redis → 告警生成（含去重）→ 工单发起 → 待办审批 → 工单/告警/设备状态回写；以及 Redis → 明细落库 → 小时/日聚合 → AI 能耗诊断。可放心写。
- ✅ **工单审批流程**：待办生成、审批完成、状态回写全链路已实测跑通，可以写「告警 → 工单 → 审批闭环」。
- ✅ **权限标识已对齐**：设备分组、工单的权限标识已修正为与菜单 SQL 一致，可放心写「接口级权限控制」。
- ⚠️ **定位是「后端开发」**：前端是独立仓库，本仓库只有后端，不要写「全栈」。
- ⚠️ **复现依赖**：本地复跑完整链路需启动 EMQX 与 SnailJob（步骤见 README 第七节）；流程定义需先执行 `tablechange/asset-work-order-flow.sql`。
- ⚠️ **量化数据**：本文件第 3 节带 `[X]` 的数字是占位，未实测的数据不要编造。

---

## 六、文件索引（面试前复习用）

- 告警引擎：[AssetAlarmRuleMatcher.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/alarm/AssetAlarmRuleMatcher.java)
- MQTT 接入：[AssetDeviceMqttListener.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/listener/AssetDeviceMqttListener.java)
- 定时任务：[RealtimeFlushJob.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/job/RealtimeFlushJob.java)、[HourlyAggregateJob.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/job/HourlyAggregateJob.java)、[DailyArchiveJob.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/job/DailyArchiveJob.java)
- AI 诊断：[AssetEnergyDiagnosisServiceImpl.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/service/impl/AssetEnergyDiagnosisServiceImpl.java)
- 聚合实现：[AssetDeviceMetricsAggregateServiceImpl.java](../ruoyi-modules/ruoyi-asset/src/main/java/org/dromara/asset/service/impl/AssetDeviceMetricsAggregateServiceImpl.java)
- 工作流权限修复：[FlwTaskServiceImpl.java](../ruoyi-modules/ruoyi-workflow/src/main/java/org/dromara/workflow/service/impl/FlwTaskServiceImpl.java)
- 工单流程定义 SQL：[asset-work-order-flow.sql](../script/sql/tablechange/asset-work-order-flow.sql)
