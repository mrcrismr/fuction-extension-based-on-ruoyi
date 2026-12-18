package org.dromara.asset.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 告警升级工单业务对象 asset_work_order
 *
 * @author jiabo
 */
@Data
public class AssetWorkOrderBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 告警ID
     */
    private Long alarmId;

    /**
     * 工单状态
     */
    private String status;

}
