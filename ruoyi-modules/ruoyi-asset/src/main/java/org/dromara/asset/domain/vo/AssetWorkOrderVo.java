package org.dromara.asset.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.dromara.asset.domain.AssetWorkOrder;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 告警升级工单视图对象 asset_work_order
 *
 * @author jiabo
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AssetWorkOrder.class)
public class AssetWorkOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 工单ID
     */
    @ExcelProperty(value = "工单ID")
    private Long workOrderId;

    /**
     * 设备ID
     */
    @ExcelProperty(value = "设备ID")
    private Long deviceId;

    /**
     * 告警ID
     */
    @ExcelProperty(value = "告警ID")
    private Long alarmId;

    /**
     * 工单标题
     */
    @ExcelProperty(value = "工单标题")
    private String title;

    /**
     * 工单状态
     */
    @ExcelProperty(value = "工单状态")
    private String status;

    /**
     * 流程实例ID
     */
    @ExcelProperty(value = "流程实例ID")
    private Long instanceId;

    /**
     * 设备SN（回填）
     */
    @ExcelProperty(value = "设备SN")
    private String deviceSn;

    /**
     * 设备名称（回填）
     */
    @ExcelProperty(value = "设备名称")
    private String deviceName;

    /**
     * 创建时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人ID")
    private Long createBy;

    /**
     * 创建人账号（翻译）
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    @ExcelProperty(value = "创建人账号")
    private String createByName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
