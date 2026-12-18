package org.dromara.asset.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.asset.domain.AssetAlarmRule;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 设备告警规则业务对象 asset_alarm_rule
 *
 * @author jiabo
 */
@Data
@AutoMapper(target = AssetAlarmRule.class, reverseConvertGenerate = false)
public class AssetAlarmRuleBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @NotNull(message = "规则ID不能为空", groups = { EditGroup.class })
    private Long ruleId;

    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String ruleName;

    /**
     * 适用设备类型（空=全部）
     */
    private String deviceType;

    /**
     * 指标名
     */
    @NotBlank(message = "指标名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String metricName;

    /**
     * 比较符（gt/ge/lt/le/eq）
     */
    @NotBlank(message = "比较符不能为空", groups = { AddGroup.class, EditGroup.class })
    private String operator;

    /**
     * 告警阈值
     */
    @NotNull(message = "告警阈值不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal threshold;

    /**
     * 告警级别
     */
    @NotBlank(message = "告警级别不能为空", groups = { AddGroup.class, EditGroup.class })
    private String alarmLevel;

    /**
     * 告警类型编码
     */
    @NotBlank(message = "告警类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String alarmType;

    /**
     * 是否启用（0停用 1启用）
     */
    private String enabled;

    /**
     * 备注
     */
    private String remark;

}
