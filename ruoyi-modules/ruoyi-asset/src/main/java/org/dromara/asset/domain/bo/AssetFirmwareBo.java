package org.dromara.asset.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.asset.domain.AssetFirmware;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;

import java.io.Serial;
import java.io.Serializable;

/**
 * 固件版本业务对象 asset_firmware
 *
 * @author jiabo
 */
@Data
@AutoMapper(target = AssetFirmware.class, reverseConvertGenerate = false)
public class AssetFirmwareBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 固件ID
     */
    @NotNull(message = "固件ID不能为空", groups = {EditGroup.class})
    private Long firmwareId;

    /**
     * 版本号
     */
    @NotBlank(message = "版本号不能为空", groups = {AddGroup.class, EditGroup.class})
    private String firmwareVersion;

    /**
     * 适用设备类型
     */
    @NotBlank(message = "设备类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String deviceType;

    /**
     * 固件文件URL
     */
    private String fileUrl;

    /**
     * 文件MD5
     */
    private String fileMd5;

    /**
     * 发布说明
     */
    private String releaseNotes;

    /**
     * 状态(0禁用 1启用)
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
