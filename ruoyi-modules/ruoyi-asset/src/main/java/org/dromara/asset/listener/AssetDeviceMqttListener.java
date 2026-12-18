package org.dromara.asset.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.alarm.AssetAlarmRuleMatcher;
import org.dromara.asset.domain.bo.AssetDeviceReportBo;
import org.dromara.asset.service.IAssetRealtimeDataService;
import org.dromara.mica.mqtt.codec.MqttQoS;
import org.dromara.mica.mqtt.codec.message.MqttPublishMessage;
import org.dromara.mica.mqtt.core.annotation.MqttClientSubscribe;
import org.springframework.stereotype.Component;

/**
 * 设备 MQTT 上报监听器
 *
 * <p>订阅主题：{@code asset/+/report}（其中 {@code +} 为单层通配，匹配设备 SN）。
 * 收到上报后写入 Redis 实时缓存（3.2 的 IAssetRealtimeDataService）。</p>
 *
 * @author jiabo
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AssetDeviceMqttListener {

    private final IAssetRealtimeDataService assetRealtimeDataService;
    private final AssetAlarmRuleMatcher alarmRuleMatcher;

    /**
     * 处理设备上报：解析 JSON 后写入实时缓存
     *
     * @param topic   消息主题，如 asset/DEV001/report
     * @param message 原始 mqtt 消息
     * @param report  反序列化后的上报体（含 sn 与指标）
     */
    @MqttClientSubscribe(value = "asset/+/report", qos = MqttQoS.QOS1)
    public void onDeviceReport(String topic, MqttPublishMessage message, AssetDeviceReportBo report) {
        log.info("收到设备上报 => topic: {}, sn: {}, metrics: {}", topic, report.getSn(), report.getMetrics());
        assetRealtimeDataService.saveRealtimeData(report.getSn(), report.getMetrics());
        alarmRuleMatcher.match(report.getSn(), report.getMetrics());
    }
}