package org.dromara.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.constant.AssetRedisKeys;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.bo.AssetDeviceBo;
import org.dromara.asset.domain.vo.AssetDeviceVo;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.service.IAssetDeviceService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.utils.CacheUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 设备台账 Service 实现
 *
 * @author jiabo
 */
@RequiredArgsConstructor
@Service
public class AssetDeviceServiceImpl implements IAssetDeviceService {

    private final AssetDeviceMapper assetDeviceMapper;

    @Cacheable(cacheNames = AssetRedisKeys.ASSET_DEVICE_CACHE, key = "#deviceId")
    @Override
    public AssetDeviceVo queryById(Long deviceId) {
        return assetDeviceMapper.selectVoById(deviceId);
    }

    @Override
    public PageResult<AssetDeviceVo> queryPageList(AssetDeviceBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetDevice> lqw = buildQueryWrapper(bo);
        Page<AssetDeviceVo> result = assetDeviceMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AssetDeviceVo> queryList(AssetDeviceBo bo) {
        return assetDeviceMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<AssetDevice> buildQueryWrapper(AssetDeviceBo bo) {
        LambdaQueryWrapper<AssetDevice> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getDeviceSn()), AssetDevice::getDeviceSn, bo.getDeviceSn());
        lqw.like(StringUtils.isNotBlank(bo.getDeviceName()), AssetDevice::getDeviceName, bo.getDeviceName());
        lqw.eq(StringUtils.isNotBlank(bo.getDeviceType()), AssetDevice::getDeviceType, bo.getDeviceType());
        lqw.eq(bo.getGroupId() != null, AssetDevice::getGroupId, bo.getGroupId());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), AssetDevice::getStatus, bo.getStatus());
        lqw.orderByDesc(AssetDevice::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AssetDeviceBo bo) {
        validSnUnique(bo.getDeviceSn(), null);
        AssetDevice add = MapstructUtils.convert(bo, AssetDevice.class);
        return assetDeviceMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(AssetDeviceBo bo) {
        validSnUnique(bo.getDeviceSn(), bo.getDeviceId());
        AssetDevice update = MapstructUtils.convert(bo, AssetDevice.class);
        Boolean result = assetDeviceMapper.updateById(update) > 0;
        // 更新成功后淘汰详情缓存，避免读到旧数据
        if (result) {
            CacheUtils.evict(AssetRedisKeys.ASSET_DEVICE_CACHE, bo.getDeviceId());
        }
        return result;
    }

    private void validSnUnique(String sn, Long excludeId) {
        LambdaQueryWrapper<AssetDevice> lqw = Wrappers.lambdaQuery();
        lqw.eq(AssetDevice::getDeviceSn, sn);
        lqw.ne(excludeId != null, AssetDevice::getDeviceId, excludeId);
        if (assetDeviceMapper.exists(lqw)) {
            throw new ServiceException("设备SN已存在: " + sn);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<AssetDevice> list = assetDeviceMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        Boolean result = assetDeviceMapper.deleteByIds(ids) > 0;
        // 删除成功后逐个淘汰详情缓存
        if (result) {
            ids.forEach(id -> CacheUtils.evict(AssetRedisKeys.ASSET_DEVICE_CACHE, id));
        }
        return result;
    }
}
