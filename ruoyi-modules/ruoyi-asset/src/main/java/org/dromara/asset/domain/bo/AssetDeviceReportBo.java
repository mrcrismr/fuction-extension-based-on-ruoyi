package org.dromara.asset.domain.bo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 设备 MQTT 上报消息体
 *
 * <p>对应 payload JSON：
 * <pre>{@code
 * {"sn":"DEV001","metrics":{"temperature":25.3,"power":120.5,"humidity":60}}
 * }</pre></p>
 *
 * @author jiabo
 */
@Data
@NoArgsConstructor
public class AssetDeviceReportBo {

    /**
     * 设备 SN（与 asset_device.device_sn 对应）
     */
    private String sn;

    /**
     * 指标集合，key = 指标名，value = 指标值
     */
    private Map<String, Object> metrics;
}