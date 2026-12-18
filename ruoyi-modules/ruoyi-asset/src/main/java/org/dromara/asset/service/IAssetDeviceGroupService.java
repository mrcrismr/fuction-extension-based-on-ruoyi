package org.dromara.asset.service;

import org.dromara.asset.domain.AssetDeviceGroup;
import org.dromara.asset.domain.bo.AssetDeviceGroupBo;
import org.dromara.asset.domain.vo.AssetDeviceGroupVo;

import java.util.Collection;
import java.util.List;

/**
 * 设备分组 Service 接口
 *
 * @author jiabo
 */
public interface IAssetDeviceGroupService {

    AssetDeviceGroupVo queryById(Long groupId);

    List<AssetDeviceGroupVo> queryList(AssetDeviceGroupBo bo);

    Boolean insertByBo(AssetDeviceGroupBo bo);

    Boolean updateByBo(AssetDeviceGroupBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
