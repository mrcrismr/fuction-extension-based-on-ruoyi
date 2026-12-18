package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 设备告警规则对象 asset_alarm_rule
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_alarm_rule")
public class AssetAlarmRule extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "rule_id")
    private Long ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 适用设备类型（空=全部，字典 asset_device_type）
     */
    private String deviceType;

    /**
     * 指标名（temperature/power/humidity...）
     */
    private String metricName;

    /**
     * 比较符（gt/ge/lt/le/eq）
     */
    private String operator;

    /**
     * 告警阈值
     */
    private BigDecimal threshold;

    /**
     * 告警级别（字典 alarm_level：1-4）
     */
    private String alarmLevel;

    /**
     * 告警类型编码（temperature_high/power_overload...）
     */
    private String alarmType;

    /**
     * 是否启用（0停用 1启用）
     */
    private String enabled;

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
