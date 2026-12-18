package org.dromara.asset.constant;

/**
 * 资产模块 Redis Key 常量定义
 *
 * <p>约定：Redis key 统一不加全局前缀（项目 redisson.keyPrefix 当前为空），
 * 本模块所有 key 以业务前缀 {@code asset:} 开头，避免与其他模块冲突。</p>
 *
 * @author jiabo
 */
public final class AssetRedisKeys {

    private AssetRedisKeys() {
    }

    /**
     * 设备实时数据 key 前缀：{@code asset:realtime:}
     * <p>完整 key = {@code asset:realtime:{deviceSn}}，在 Redis 中为 HASH 结构：</p>
     * <ul>
     *   <li>field = 指标名，如 temperature、power、humidity</li>
     *   <li>value = 指标值</li>
     * </ul>
     */
    public static final String ASSET_REALTIME_KEY_PREFIX = "asset:realtime:";

    /**
     * 实时数据 HASH 中记录“采集时间”的 field 名
     */
    public static final String REALTIME_FIELD_COLLECT_TIME = "collect_time";

    /**
     * 设备台账详情 Spring Cache 缓存名
     * <p>格式：缓存名#TTL，这里 TTL = 30 分钟</p>
     */
    public static final String ASSET_DEVICE_CACHE = "asset:device#30m";

    /**
     * 拼装设备实时数据 Redis key
     *
     * @param deviceSn 设备 SN（唯一标识，asset_device.device_sn）
     * @return 完整 Redis key，形如 {@code asset:realtime:DEV001}
     */
    public static String realtimeKey(String deviceSn) {
        return ASSET_REALTIME_KEY_PREFIX + deviceSn;
    }
}