package org.dromara.asset.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.dromara.asset.domain.AssetAlarm;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 告警记录视图对象 asset_alarm
 *
 * @author jiabo
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AssetAlarm.class)
public class AssetAlarmVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 告警ID
     */
    @ExcelProperty(value = "告警ID")
    private Long alarmId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备SN
     */
    @ExcelProperty(value = "设备SN")
    private String deviceSn;

    /**
     * 设备名称
     */
    @ExcelProperty(value = "设备名称")
    private String deviceName;

    /**
     * 告警类型
     */
    @ExcelProperty(value = "告警类型")
    private String alarmType;

    /**
     * 告警级别（字典翻译）
     */
    @ExcelProperty(value = "告警级别")
    @Translation(type = TransConstant.DICT_TYPE_TO_LABEL, other = "alarm_level")
    private String alarmLevel;

    /**
     * 触发告警的指标值
     */
    @ExcelProperty(value = "指标值")
    private String alarmValue;

    /**
     * 告警阈值
     */
    @ExcelProperty(value = "告警阈值")
    private String threshold;

    /**
     * 告警时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "告警时间")
    private LocalDateTime alarmTime;

    /**
     * 处理时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "处理时间")
    private LocalDateTime resolveTime;

    /**
     * 处理人
     */
    private Long handler;

    /**
     * 处理人名称（翻译）
     */
    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "handler")
    @ExcelProperty(value = "处理人")
    private String handlerName;

    /**
     * 状态（0未处理 1处理中 2已处理 3已忽略）
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 版本
     */
    private Long version;

}
