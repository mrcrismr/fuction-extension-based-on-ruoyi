package org.dromara.asset.job;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.model.dto.ExecuteResult;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.constant.AssetRedisKeys;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.AssetDeviceMetrics;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.mapper.AssetDeviceMetricsMapper;
import org.dromara.asset.service.IAssetRealtimeDataService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 实时数据落库任务（SnailJob）
 *
 * <p>将 Redis 中的设备实时数据（HASH）批量落库为 asset_device_metrics 明细行。
 * 调度 cron 在 SnailJob 控制台配置（建议每 5 分钟一次）。</p>
 *
 * @author jiabo
 */
@Slf4j
@Component
@RequiredArgsConstructor
@JobExecutor(name = "realtimeFlushJob")
public class RealtimeFlushJob {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AssetDeviceMapper assetDeviceMapper;
    private final AssetDeviceMetricsMapper assetDeviceMetricsMapper;
    private final IAssetRealtimeDataService assetRealtimeDataService;

    /**
     * 执行实时数据落库。
     *
     * @param jobArgs 任务参数
     * @return 执行结果
     */
    public ExecuteResult jobExecute(JobArgs jobArgs) {
        List<AssetDevice> devices = assetDeviceMapper.selectList(Wrappers.lambdaQuery());
        if (CollUtil.isEmpty(devices)) {
            return ExecuteResult.success("无设备，跳过");
        }
        List<AssetDeviceMetrics> rows = new ArrayList<>();
        for (AssetDevice device : devices) {
            Map<String, Object> realtime = assetRealtimeDataService.getRealtimeData(device.getDeviceSn());
            if (CollUtil.isEmpty(realtime)) {
                continue;
            }
            LocalDateTime collectTime = parseCollectTime(realtime.get(AssetRedisKeys.REALTIME_FIELD_COLLECT_TIME));
            // 同一份采集快照（设备+采集时间）已落库则跳过，避免定时任务重复写入
            boolean flushed = assetDeviceMetricsMapper.exists(Wrappers.<AssetDeviceMetrics>lambdaQuery()
                .eq(AssetDeviceMetrics::getDeviceId, device.getDeviceId())
                .eq(AssetDeviceMetrics::getCollectTime, collectTime));
            if (flushed) {
                continue;
            }
            realtime.forEach((metricName, value) -> {
                if (AssetRedisKeys.REALTIME_FIELD_COLLECT_TIME.equals(metricName)) {
                    return;
                }
                BigDecimal metricValue = toBigDecimal(value);
                if (metricValue == null) {
                    return;
                }
                AssetDeviceMetrics metrics = new AssetDeviceMetrics();
                metrics.setDeviceId(device.getDeviceId());
                metrics.setMetricName(metricName);
                metrics.setMetricValue(metricValue);
                metrics.setCollectTime(collectTime);
                rows.add(metrics);
            });
        }
        if (CollUtil.isNotEmpty(rows)) {
            assetDeviceMetricsMapper.insertBatch(rows);
        }
        log.info("实时数据落库完成，共 {} 条", rows.size());
        return ExecuteResult.success("实时数据落库成功，共 " + rows.size() + " 条");
    }

    /**
     * 解析采集时间，失败时回退为当前时间
     */
    private LocalDateTime parseCollectTime(Object value) {
        String str = Convert.toStr(value);
        try {
            return LocalDateTime.parse(str, DATETIME_FORMATTER);
        } catch (Exception e) {
            log.warn("采集时间解析失败 => {}", str);
            return LocalDateTime.now();
        }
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
