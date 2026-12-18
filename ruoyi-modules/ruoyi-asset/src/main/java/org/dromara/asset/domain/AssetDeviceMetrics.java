package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备历史指标数据对象 asset_device_metrics
 *
 * <p>时序明细表：由 SnailJob 定时任务从 Redis 实时数据落库生成，append-only。</p>
 *
 * @author jiabo
 */
@Data
@TableName("asset_device_metrics")
public class AssetDeviceMetrics implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "metrics_id")
    private Long metricsId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 指标名（temperature/humidity/power...）
     */
    private String metricName;

    /**
     * 指标值
     */
    private BigDecimal metricValue;

    /**
     * 单位
     */
    private String unit;

    /**
     * 采集时间
     */
    private LocalDateTime collectTime;

    /**
     * 所属租户ID
     */
    private Long tenantId;

}
