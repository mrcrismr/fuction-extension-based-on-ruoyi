package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备指标日聚合对象 asset_device_metrics_day
 *
 * <p>日级统计表：由 dailyArchiveJob 按自然日聚合 asset_device_metrics_hour 生成，时间窗覆盖写。</p>
 *
 * @author jiabo
 */
@Data
@TableName("asset_device_metrics_day")
public class AssetDeviceMetricsDay implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 指标名（temperature/humidity/power...）
     */
    private String metricName;

    /**
     * 统计日期
     */
    private LocalDate statDate;

    /**
     * 平均值
     */
    private BigDecimal avgValue;

    /**
     * 峰值
     */
    private BigDecimal maxValue;

    /**
     * 谷值
     */
    private BigDecimal minValue;

    /**
     * 采集次数
     */
    @TableField("`count`")
    private Integer sampleCount;

    /**
     * 所属租户ID
     */
    private Long tenantId;

}
