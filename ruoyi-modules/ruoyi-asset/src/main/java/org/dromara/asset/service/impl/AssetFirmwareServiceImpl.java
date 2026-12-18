package org.dromara.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.AssetFirmware;
import org.dromara.asset.domain.bo.AssetFirmwareBo;
import org.dromara.asset.domain.vo.AssetFirmwareVo;
import org.dromara.asset.mapper.AssetFirmwareMapper;
import org.dromara.asset.service.IAssetFirmwareService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@Service
public class AssetFirmwareServiceImpl implements IAssetFirmwareService {

    private final AssetFirmwareMapper assetFirmwareMapper;

    @Override
    public AssetFirmwareVo queryById(Long firmwareId) {
        return assetFirmwareMapper.selectVoById(firmwareId);
    }

    @Override
    public PageResult<AssetFirmwareVo> queryPageList(AssetFirmwareBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetFirmware> lqw = buildQueryWrapper(bo);
        Page<AssetFirmwareVo> result = assetFirmwareMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AssetFirmwareVo> queryList(AssetFirmwareBo bo) {
        return assetFirmwareMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<AssetFirmware> buildQueryWrapper(AssetFirmwareBo bo) {
        LambdaQueryWrapper<AssetFirmware> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getFirmwareVersion()), AssetFirmware::getFirmwareVersion, bo.getFirmwareVersion());
        lqw.eq(StringUtils.isNotBlank(bo.getDeviceType()), AssetFirmware::getDeviceType, bo.getDeviceType());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), AssetFirmware::getStatus, bo.getStatus());
        lqw.orderByDesc(AssetFirmware::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AssetFirmwareBo bo) {
        // 同一设备类型下版本号唯一
        validVersionUnique(bo.getDeviceType(), bo.getFirmwareVersion(), null);
        AssetFirmware add = MapstructUtils.convert(bo, AssetFirmware.class);
        return assetFirmwareMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(AssetFirmwareBo bo) {
        validVersionUnique(bo.getDeviceType(), bo.getFirmwareVersion(), bo.getFirmwareId());
        AssetFirmware update = MapstructUtils.convert(bo, AssetFirmware.class);
        return assetFirmwareMapper.updateById(update) > 0;
    }

    private void validVersionUnique(String deviceType, String version, Long excludeId) {
        LambdaQueryWrapper<AssetFirmware> lqw = Wrappers.lambdaQuery();
        lqw.eq(AssetFirmware::getDeviceType, deviceType);
        lqw.eq(AssetFirmware::getFirmwareVersion, version);
        lqw.ne(excludeId != null, AssetFirmware::getFirmwareId, excludeId);
        if (assetFirmwareMapper.exists(lqw)) {
            throw new ServiceException("该设备类型下版本号已存在: " + version);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<AssetFirmware> list = assetFirmwareMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return assetFirmwareMapper.deleteByIds(ids) > 0;
    }
}