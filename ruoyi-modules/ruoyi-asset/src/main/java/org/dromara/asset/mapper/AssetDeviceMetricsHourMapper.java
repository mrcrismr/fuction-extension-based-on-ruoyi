package org.dromara.asset.mapper;

import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetDeviceMetricsHour;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备指标小时聚合Mapper接口
 *
 * <p>小时聚合为跨明细表的 GROUP BY 统计，SQL 写在对应 XML 中。</p>
 *
 * @author jiabo
 */
public interface AssetDeviceMetricsHourMapper extends BaseMapperPlus<AssetDeviceMetricsHour, AssetDeviceMetricsHour> {

    /**
     * 按时间窗聚合明细表，返回每组「设备 + 指标」的统计结果。
     *
     * @param start 窗口起点（含）
     * @param end   窗口终点（不含）
     * @return 聚合结果列表（statTime 由调用方回填）
     */
    List<AssetDeviceMetricsHour> selectHourAggregate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
