package org.dromara.asset.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.domain.AssetDeviceMetrics;
import org.dromara.asset.domain.AssetDeviceMetricsDay;
import org.dromara.asset.domain.AssetDeviceMetricsHour;
import org.dromara.asset.mapper.AssetDeviceMetricsDayMapper;
import org.dromara.asset.mapper.AssetDeviceMetricsHourMapper;
import org.dromara.asset.mapper.AssetDeviceMetricsMapper;
import org.dromara.asset.service.IAssetDeviceMetricsAggregateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备指标聚合 Service 实现
 *
 * @author jiabo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetDeviceMetricsAggregateServiceImpl implements IAssetDeviceMetricsAggregateService {

    private final AssetDeviceMetricsHourMapper hourMapper;
    private final AssetDeviceMetricsDayMapper dayMapper;
    private final AssetDeviceMetricsMapper metricsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int aggregateHour(LocalDateTime start, LocalDateTime end) {
        // 1. 删除窗口旧数据（时间窗覆盖写，保证幂等）
        hourMapper.delete(Wrappers.<AssetDeviceMetricsHour>lambdaQuery()
            .eq(AssetDeviceMetricsHour::getStatTime, start));

        // 2. 聚合明细
        List<AssetDeviceMetricsHour> aggregates = hourMapper.selectHourAggregate(start, end);
        if (CollUtil.isEmpty(aggregates)) {
            return 0;
        }

        // 3. 回填窗口起点
        aggregates.forEach(row -> row.setStatTime(start));

        // 4. 批量写入（雪花主键自动生成）
        hourMapper.insertBatch(aggregates);
        log.info("小时聚合完成，窗口 [{} ~ {}]，共 {} 组", start, end, aggregates.size());
        return aggregates.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int aggregateDay(LocalDateTime start, LocalDateTime end) {
        LocalDate statDate = start.toLocalDate();
        // 1. 删除当天旧数据（覆盖写，保证幂等）
        dayMapper.delete(Wrappers.<AssetDeviceMetricsDay>lambdaQuery()
            .eq(AssetDeviceMetricsDay::getStatDate, statDate));

        // 2. 从小时表聚合（加权平均）
        List<AssetDeviceMetricsDay> aggregates = dayMapper.selectDayAggregate(start, end);
        if (CollUtil.isEmpty(aggregates)) {
            return 0;
        }

        // 3. 回填统计日期
        aggregates.forEach(row -> row.setStatDate(statDate));

        // 4. 批量写入
        dayMapper.insertBatch(aggregates);
        log.info("日聚合完成，窗口 [{} ~ {}]，共 {} 组", start, end, aggregates.size());
        return aggregates.size();
    }

    @Override
    public int cleanExpiredDetail(LocalDateTime threshold) {
        int deleted = metricsMapper.delete(Wrappers.<AssetDeviceMetrics>lambdaQuery()
            .lt(AssetDeviceMetrics::getCollectTime, threshold));
        log.info("清理过期明细完成，阈值 {}，删除 {} 行", threshold, deleted);
        return deleted;
    }

}
