package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 固件版本对象 asset_firmware
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_firmware")
public class AssetFirmware extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 固件ID
     */
    @TableId(value = "firmware_id")
    private Long firmwareId;

    /**
     * 版本号
     */
    private String firmwareVersion;

    /**
     * 适用设备类型(字典 asset_device_type)
     */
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
