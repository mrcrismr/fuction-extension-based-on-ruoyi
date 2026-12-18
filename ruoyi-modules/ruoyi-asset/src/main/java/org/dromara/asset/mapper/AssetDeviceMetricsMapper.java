package org.dromara.asset.mapper;

import org.dromara.asset.domain.AssetDeviceMetrics;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

/**
 * 设备历史指标数据Mapper接口
 *
 * <p>时序明细表，仅由定时任务批量写入与聚合读取，无需数据权限与 Vo 转换。</p>
 *
 * @author jiabo
 */
public interface AssetDeviceMetricsMapper extends BaseMapperPlus<AssetDeviceMetrics, AssetDeviceMetrics> {

}
