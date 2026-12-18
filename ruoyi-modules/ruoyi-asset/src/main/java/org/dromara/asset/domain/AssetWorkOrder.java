package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 告警升级工单对象 asset_work_order
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_work_order")
public class AssetWorkOrder extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 工单ID
     */
    @TableId(value = "work_order_id")
    private Long workOrderId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 告警ID
     */
    private Long alarmId;

    /**
     * 工单标题
     */
    private String title;

    /**
     * 工单状态（draft/waiting/finish/cancel/back/invalid/termination）
     */
    private String status;

    /**
     * 流程实例ID
     */
    private Long instanceId;

    /**
     * 乐观锁版本号
     */
    @Version
    private Long version;

    /**
     * 删除标志
     */
    @TableLogic
    private Long delFlag;

    /**
     * 备注
     */
    private String remark;

}
