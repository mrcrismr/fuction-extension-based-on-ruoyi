package org.dromara.asset.alarm;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.constant.AssetRedisKeys;
import org.dromara.asset.domain.AssetAlarm;
import org.dromara.asset.domain.AssetAlarmRule;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.mapper.AssetAlarmMapper;
import org.dromara.asset.mapper.AssetAlarmRuleMapper;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.service.IAssetWorkOrderService;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.redis.utils.CacheUtils;
import org.dromara.common.redis.utils.RedisUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 告警规则匹配引擎
 *
 * <p>设备每次 MQTT 上报后异步触发，将上报指标与「启用」的告警规则逐条比对，
 * 命中则写入告警记录（asset_alarm）并将设备状态置为「告警」。</p>
 *
 * <p>幂等去重：同一设备 + 同一指标，在去重窗口内只告警一次，避免持续超标刷屏。</p>
 *
 * @author jiabo
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AssetAlarmRuleMatcher {

    /** 告警幂等去重窗口：窗口内同一设备同一指标只告警一次 */
    private static final Duration DEDUP_WINDOW = Duration.ofMinutes(5);

    /** 告警幂等 key 前缀 */
    private static final String DEDUP_KEY_PREFIX = "asset:alarm:dedup:";

    /** 设备状态：告警 */
    private static final String DEVICE_STATUS_ALARM = "2";

    private final AssetAlarmRuleMapper assetAlarmRuleMapper;
    private final AssetDeviceMapper assetDeviceMapper;
    private final AssetAlarmMapper assetAlarmMapper;
    private final IAssetWorkOrderService assetWorkOrderService;

    /**
     * 匹配告警规则（异步执行）
     *
     * @param deviceSn 设备 SN
     * @param metrics  上报指标，key = 指标名，value = 指标值
     */
    @Async
    public void match(String deviceSn, Map<String, Object> metrics) {
        if (StringUtils.isBlank(deviceSn) || CollUtil.isEmpty(metrics)) {
            return;
        }
        // 1. 按 SN 查设备
        AssetDevice device = assetDeviceMapper.selectOne(
            Wrappers.<AssetDevice>lambdaQuery().eq(AssetDevice::getDeviceSn, deviceSn));
        if (device == null) {
            log.warn("告警规则匹配跳过：设备不存在 => sn: {}", deviceSn);
            return;
        }
        // 2. 拉取启用规则
        List<AssetAlarmRule> rules = assetAlarmRuleMapper.selectList(
            Wrappers.<AssetAlarmRule>lambdaQuery().eq(AssetAlarmRule::getEnabled, "1"));
        if (CollUtil.isEmpty(rules)) {
            return;
        }
        // 3. 逐条匹配
        rules.forEach(rule -> tryFire(device, rule, metrics));
    }

    /**
     * 单条规则匹配，命中且未去重则写告警并置设备为告警态
     */
    private void tryFire(AssetDevice device, AssetAlarmRule rule, Map<String, Object> metrics) {
        // 设备类型匹配：规则为空(全部) 或 与设备类型一致
        if (StringUtils.isNotBlank(rule.getDeviceType())
            && !rule.getDeviceType().equals(device.getDeviceType())) {
            return;
        }
        // 指标存在性
        if (!metrics.containsKey(rule.getMetricName())) {
            return;
        }
        BigDecimal value = toBigDecimal(metrics.get(rule.getMetricName()));
        if (value == null) {
            return;
        }
        AlarmOperator operator = AlarmOperator.of(rule.getOperator());
        if (operator == null) {
            log.warn("告警规则存在非法比较符 => ruleId: {}, operator: {}", rule.getRuleId(), rule.getOperator());
            return;
        }
        if (!operator.test(value, rule.getThreshold())) {
            return;
        }
        // 幂等去重
        String dedupKey = DEDUP_KEY_PREFIX + device.getDeviceSn() + ":" + rule.getMetricName();
        if (!RedisUtils.setObjectIfAbsent(dedupKey, "1", DEDUP_WINDOW)) {
            return;
        }
        saveAlarm(device, rule, value);
        markDeviceAlarm(device);
    }

    /**
     * 写入告警记录
     */
    private void saveAlarm(AssetDevice device, AssetAlarmRule rule, BigDecimal value) {
        AssetAlarm alarm = new AssetAlarm();
        alarm.setDeviceId(device.getDeviceId());
        alarm.setAlarmType(rule.getAlarmType());
        alarm.setAlarmLevel(rule.getAlarmLevel());
        alarm.setAlarmValue(value.toPlainString());
        alarm.setThreshold(rule.getThreshold().toPlainString());
        alarm.setAlarmTime(LocalDateTime.now());
        alarm.setStatus("0");
        assetAlarmMapper.insert(alarm);
        log.info("触发告警 => deviceSn: {}, metric: {}, value: {}, threshold: {}, level: {}",
            device.getDeviceSn(), rule.getMetricName(), value.toPlainString(),
            rule.getThreshold().toPlainString(), rule.getAlarmLevel());
        // 紧急(4)告警自动升级工单；工单发起失败不影响告警主流程
        if ("4".equals(rule.getAlarmLevel())) {
            try {
                assetWorkOrderService.escalateToWorkOrder(alarm);
            } catch (Exception e) {
                log.error("告警升级工单发起失败 => alarmId: {}, level: {}", alarm.getAlarmId(), rule.getAlarmLevel(), e);
            }
        }
    }

    /**
     * 将设备状态置为「告警」
     */
    private void markDeviceAlarm(AssetDevice device) {
        if (!DEVICE_STATUS_ALARM.equals(device.getStatus())) {
            assetDeviceMapper.update(null,
                Wrappers.<AssetDevice>lambdaUpdate()
                    .eq(AssetDevice::getDeviceId, device.getDeviceId())
                    .set(AssetDevice::getStatus, DEVICE_STATUS_ALARM));
        }
        // 状态变更后淘汰设备详情缓存，避免详情接口读到旧状态
        CacheUtils.evict(AssetRedisKeys.ASSET_DEVICE_CACHE, device.getDeviceId());
    }

    /**
     * 指标值转 BigDecimal，无法转换返回 null
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Convert.toBigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("指标值无法转为数值 => value: {}", value);
            return null;
        }
    }
}
