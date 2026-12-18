package org.dromara.asset.service;

import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.bo.AssetDeviceBo;
import org.dromara.asset.domain.vo.AssetDeviceVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 设备台账 Service 接口
 *
 * @author jiabo
 */
public interface IAssetDeviceService {

    AssetDeviceVo queryById(Long deviceId);

    PageResult<AssetDeviceVo> queryPageList(AssetDeviceBo bo, PageQuery pageQuery);

    List<AssetDeviceVo> queryList(AssetDeviceBo bo);

    Boolean insertByBo(AssetDeviceBo bo);

    Boolean updateByBo(AssetDeviceBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
