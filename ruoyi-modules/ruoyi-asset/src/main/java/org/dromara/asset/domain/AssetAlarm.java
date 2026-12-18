package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 告警记录对象 asset_alarm
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_alarm")
public class AssetAlarm extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 告警ID
     */
    @TableId(value = "alarm_id")
    private Long alarmId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 告警类型（temperature_high/power_overload...）
     */
    private String alarmType;

    /**
     * 告警级别（字典 alarm_level）
     */
    private String alarmLevel;

    /**
     * 触发告警的指标值
     */
    private String alarmValue;

    /**
     * 告警阈值
     */
    private String threshold;

    /**
     * 告警时间
     */
    private LocalDateTime alarmTime;

    /**
     * 处理时间
     */
    private LocalDateTime resolveTime;

    /**
     * 处理人
     */
    private Long handler;

    /**
     * 状态（0未处理 1处理中 2已处理 3已忽略）
     */
    private String status;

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
