package org.dromara.asset.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备台账视图对象 asset_device
 *
 * @author jiabo
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AssetDevice.class)
public class AssetDeviceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    @ExcelProperty(value = "设备ID")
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
     * 设备类型（字典翻译）
     */
    @ExcelProperty(value = "设备类型")
    @Translation(type = TransConstant.DICT_TYPE_TO_LABEL, other = "asset_device_type")
    private String deviceType;

    /**
     * 所属分组ID
     */
    @ExcelProperty(value = "所属分组ID")
    private Long groupId;

    /**
     * 固件版本
     */
    @ExcelProperty(value = "固件版本")
    private String firmwareVersion;

    /**
     * 部署位置
     */
    @ExcelProperty(value = "部署位置")
    private String location;

    /**
     * IP地址
     */
    @ExcelProperty(value = "IP地址")
    private String ipAddress;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 最后在线时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "最后在线时间")
    private LocalDateTime lastOnlineTime;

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
