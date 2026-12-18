package org.dromara.asset.service;

import org.dromara.asset.domain.AssetAlarm;
import org.dromara.asset.domain.bo.AssetWorkOrderBo;
import org.dromara.asset.domain.vo.AssetWorkOrderVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.List;

/**
 * 告警升级工单 Service 接口
 *
 * @author jiabo
 */
public interface IAssetWorkOrderService {

    AssetWorkOrderVo queryById(Long workOrderId);

    PageResult<AssetWorkOrderVo> queryPageList(AssetWorkOrderBo bo, PageQuery pageQuery);

    List<AssetWorkOrderVo> queryList(AssetWorkOrderBo bo);

    /**
     * 告警升级为工单并发起审批流程
     *
     * @param alarm 告警记录（需已落库，含 alarmId）
     */
    void escalateToWorkOrder(AssetAlarm alarm);

}
