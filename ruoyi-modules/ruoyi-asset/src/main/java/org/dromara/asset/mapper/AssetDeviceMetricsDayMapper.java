package org.dromara.asset.mapper;

import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetDeviceMetricsDay;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备指标日聚合Mapper接口
 *
 * <p>日聚合为跨小时表的 GROUP BY 统计，SQL 写在对应 XML 中。</p>
 *
 * @author jiabo
 */
public interface AssetDeviceMetricsDayMapper extends BaseMapperPlus<AssetDeviceMetricsDay, AssetDeviceMetricsDay> {

    /**
     * 按时间窗聚合小时表，返回每组「设备 + 指标」的日统计结果。
     *
     * @param start 窗口起点（含）
     * @param end   窗口终点（不含）
     * @return 聚合结果列表（statDate 由调用方回填）
     */
    List<AssetDeviceMetricsDay> selectDayAggregate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
