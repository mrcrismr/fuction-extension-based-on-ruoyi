package org.dromara.asset.service;

import org.dromara.asset.domain.bo.AssetAlarmBo;
import org.dromara.asset.domain.vo.AssetAlarmVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.List;

/**
 * 告警记录 Service 接口
 *
 * @author jiabo
 */
public interface IAssetAlarmService {

    AssetAlarmVo queryById(Long alarmId);

    PageResult<AssetAlarmVo> queryPageList(AssetAlarmBo bo, PageQuery pageQuery);

    List<AssetAlarmVo> queryList(AssetAlarmBo bo);

    /**
     * 处理告警
     *
     * @param alarmId 告警ID
     * @param remark  处理备注
     * @return 是否成功
     */
    Boolean handle(Long alarmId, String remark);

    /**
     * 忽略告警
     *
     * @param alarmId 告警ID
     * @param remark  忽略原因
     * @return 是否成功
     */
    Boolean ignore(Long alarmId, String remark);
}
