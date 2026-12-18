package org.dromara.asset.service;

import org.dromara.asset.domain.bo.AssetFirmwareBo;
import org.dromara.asset.domain.vo.AssetFirmwareVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

import java.util.Map;

/**
 * 设备实时数据 Service
 *
 * <p>实时数据走 Redis HASH（热数据），本阶段不落库。
 * 数据写入来源预留：目前无 MQTT，后续由上报接口 / 消息 / 定时任务调用。</p>
 *
 * @author jiabo
 */
public interface IAssetRealtimeDataService {
    
    /**
     * 保存设备实时数据
     *
     * @param deviceSn 设备 SN
     * @param metrics  指标集合，key = 指标名，value = 指标值
     */
    void saveRealtimeData(String deviceSn, Map<String,Object> metrics);

    /**
     * 查询设备实时数据
     *
     * @param deviceSn 设备 SN
     * @return 实时指标，key = 指标名，value = 指标值；无数据时返回空 Map（不会为 null）
     */
    Map<String,Object> getRealtimeData(String deviceSn);
}
