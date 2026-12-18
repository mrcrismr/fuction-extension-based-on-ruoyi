package org.dromara.asset.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.asset.domain.AssetAlarm;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 告警记录业务对象 asset_alarm
 *
 * @author jiabo
 */
@Data
@AutoMapper(target = AssetAlarm.class, reverseConvertGenerate = false)
public class AssetAlarmBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 告警ID
     */
    private Long alarmId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备SN（仅查询条件，不入库）
     */
    private String deviceSn;

    /**
     * 告警类型
     */
    private String alarmType;

    /**
     * 告警级别
     */
    private String alarmLevel;

    /**
     * 状态（0未处理 1处理中 2已处理 3已忽略）
     */
    private String status;

    /**
     * 告警时间起始（仅查询条件）
     */
    private LocalDateTime beginTime;

    /**
     * 告警时间截止（仅查询条件）
     */
    private LocalDateTime endTime;

    /**
     * 备注
     */
    private String remark;

}
