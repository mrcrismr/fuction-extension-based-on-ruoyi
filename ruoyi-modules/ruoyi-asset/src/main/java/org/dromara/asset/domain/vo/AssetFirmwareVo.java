package org.dromara.asset.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.dromara.asset.domain.AssetFirmware;
import org.dromara.common.translation.annotation.Translation;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 固件版本视图对象 asset_firmware
 *
 * @author jiabo
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AssetFirmware.class)
public class AssetFirmwareVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 固件ID
     */
    @ExcelProperty(value = "固件ID")
    private Long firmwareId;

    /**
     * 版本号
     */
    @ExcelProperty(value = "版本号")
    private String firmwareVersion;

    /**
     * 适用设备类型（字典翻译）
     */
    @ExcelProperty(value = "设备类型")
    @Translation(type = TransConstant.DICT_TYPE_TO_LABEL, other = "asset_device_type")
    private String deviceType;

    /**
     * 固件文件URL
     */
    @ExcelProperty(value = "文件地址")
    private String fileUrl;

    /**
     * 文件MD5
     */
    @ExcelProperty(value = "MD5")
    private String fileMd5;

    /**
     * 发布说明
     */
    @ExcelProperty(value = "发布说明")
    private String releaseNotes;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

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
