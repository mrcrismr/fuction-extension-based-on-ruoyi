package org.dromara.asset.service.impl;

import org.dromara.asset.constant.AssetRedisKeys;
import org.dromara.asset.service.IAssetRealtimeDataService;
import org.dromara.common.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 设备实时数据 Service 实现
 *
 * @author jiabo
 */
@Service
public class AssetRealtimeDataServiceImpl implements IAssetRealtimeDataService {
      /**
     * 实时数据 key 的过期时间（模拟心跳：超过该时长未上报视为离线）
     */
    private static final Duration REALTIME_TTL = Duration.ofMinutes(5);

    /**
     * 采集时间格式化
     */
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void saveRealtimeData(String deviceSn, Map<String, Object> metrics) {
        String key = AssetRedisKeys.realtimeKey(deviceSn);
        // 1. 逐个写入指标：field = 指标名，value = 指标值
        if (metrics != null) {
            metrics.forEach((name, value) ->
                RedisUtils.setCacheMapValue(key, name, value));
        }
        // 2. 写入采集时间（固定 field，避免和指标名混在一起）
        RedisUtils.setCacheMapValue(key, AssetRedisKeys.REALTIME_FIELD_COLLECT_TIME,
            LocalDateTime.now().format(DATETIME_FORMATTER));
        // 3. 重置过期时间
        RedisUtils.expire(key, REALTIME_TTL);
    }

    @Override
    public Map<String, Object> getRealtimeData(String deviceSn) {
        return RedisUtils.getCacheMap(AssetRedisKeys.realtimeKey(deviceSn));
    }
}
