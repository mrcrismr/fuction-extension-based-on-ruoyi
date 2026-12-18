package org.dromara.asset.service;

import java.time.LocalDateTime;

/**
 * 设备指标聚合 Service
 *
 * @author jiabo
 */
public interface IAssetDeviceMetricsAggregateService {

    /**
     * 小时聚合：聚合 [start, end) 窗口内的明细数据，覆盖写小时聚合表。
     *
     * @param start 窗口起点（含）
     * @param end   窗口终点（不含）
     * @return 聚合写入的组数
     */
    int aggregateHour(LocalDateTime start, LocalDateTime end);

    /**
     * 日聚合：聚合 [start, end) 窗口内的小时数据，覆盖写日聚合表。
     *
     * @param start 窗口起点（含）
     * @param end   窗口终点（不含）
     * @return 聚合写入的组数
     */
    int aggregateDay(LocalDateTime start, LocalDateTime end);

    /**
     * 清理指定时间之前的明细数据（冷热分层）。
     *
     * @param threshold 时间阈值（不含）
     * @return 删除行数
     */
    int cleanExpiredDetail(LocalDateTime threshold);

}
