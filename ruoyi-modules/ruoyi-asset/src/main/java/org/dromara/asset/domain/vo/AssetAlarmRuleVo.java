package org.dromara.asset.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.dromara.asset.domain.AssetAlarmRule;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备告警规则视图对象 asset_alarm_rule
 *
 * @author jiabo
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AssetAlarmRule.class)
public class AssetAlarmRuleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @ExcelProperty(value = "规则ID")
    private Long ruleId;

    /**
     * 规则名称
     */
    @ExcelProperty(value = "规则名称")
    private String ruleName;

    /**
     * 设备类型（字典翻译）
     */
    @ExcelProperty(value = "设备类型")
    @Translation(type = TransConstant.DICT_TYPE_TO_LABEL, other = "asset_device_type")
    private String deviceType;

    /**
     * 指标名
     */
    @ExcelProperty(value = "指标名")
    private String metricName;

    /**
     * 比较符
     */
    @ExcelProperty(value = "比较符")
    private String operator;

    /**
     * 告警阈值
     */
    @ExcelProperty(value = "告警阈值")
    private BigDecimal threshold;

    /**
     * 告警级别（字典翻译）
     */
    @ExcelProperty(value = "告警级别")
    @Translation(type = TransConstant.DICT_TYPE_TO_LABEL, other = "alarm_level")
    private String alarmLevel;

    /**
     * 告警类型编码
     */
    @ExcelProperty(value = "告警类型")
    private String alarmType;

    /**
     * 是否启用
     */
    @ExcelProperty(value = "是否启用")
    private String enabled;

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
     * 版本
     */
    private Long version;

}
