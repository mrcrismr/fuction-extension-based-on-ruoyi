package org.dromara.asset.service;

import org.dromara.asset.domain.bo.AssetFirmwareBo;
import org.dromara.asset.domain.vo.AssetFirmwareVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 固件版本 Service 接口
 *
 * @author jiabo
 */
public interface IAssetFirmwareService {

    AssetFirmwareVo queryById(Long firmwareId);

    PageResult<AssetFirmwareVo> queryPageList(AssetFirmwareBo bo, PageQuery pageQuery);

    List<AssetFirmwareVo> queryList(AssetFirmwareBo bo);

    Boolean insertByBo(AssetFirmwareBo bo);

    Boolean updateByBo(AssetFirmwareBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
