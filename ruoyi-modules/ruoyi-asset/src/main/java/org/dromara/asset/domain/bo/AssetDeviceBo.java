package org.dromara.asset.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;

import java.io.Serial;
import java.io.Serializable;


/**
 * 设备台账业务对象 asset_device
 *
 * @author jiabo
 */
@Data
@AutoMapper(target = AssetDevice.class, reverseConvertGenerate = false)
public class AssetDeviceBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    @NotNull(message = "设备ID不能为空", groups = {EditGroup.class})
    private Long deviceId;

    /**
     * 设备SN
     */
    @NotBlank(message = "设备SN不能为空", groups = {AddGroup.class, EditGroup.class})
    private String deviceSn;

    /**
     * 设备名称
     */
    @NotBlank(message = "设备名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String deviceName;

    /**
     * 设备类型
     */
    @NotBlank(message = "设备类型不能为空", groups = {AddGroup.class, EditGroup.class})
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
    private String status;

    /**
     * 备注
     */
    private String remark;

}
