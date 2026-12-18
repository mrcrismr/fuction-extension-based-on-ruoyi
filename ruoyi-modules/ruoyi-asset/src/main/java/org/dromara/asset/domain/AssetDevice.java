package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 设备台账对象 asset_device
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_device")
public class AssetDevice extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    @TableId(value = "device_id")
    private Long deviceId;

    /**
     * 设备SN
     */
    private String deviceSn;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 所属分组ID
     */
    private Long groupId;

    /**
     * 固件版本
     */
    private String firmwareVersion;

    /**
     * 部署位置
     */
    private String location;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 状态(0离线 1在线 2告警)
     */
    @OrderBy(asc = false, sort = 1)
    private String status;

    /**
     * 最后在线时间
     */
    private LocalDateTime lastOnlineTime;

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
