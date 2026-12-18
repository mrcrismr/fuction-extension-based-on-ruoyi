package org.dromara.asset.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.asset.domain.AssetDeviceGroup;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;

/**
 * 设备分组业务对象 asset_device_group
 *
 * @author jiabo
 */
@Data
@AutoMapper(target = AssetDeviceGroup.class, reverseConvertGenerate = false)
public class AssetDeviceGroupBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分组ID
     */
    @NotNull(message = "分组ID不能为空", groups = {EditGroup.class})
    private Long groupId;

    /**
     * 父分组ID
     */
    private Long parentId;

    /**
     * 分组名称
     */
    @NotBlank(message = "分组名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String groupName;

    /**
     * 分组类型
     */
    private String groupType;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 备注
     */
    private String remark;

}
