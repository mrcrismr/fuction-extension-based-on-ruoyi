package org.dromara.asset.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 设备分组对象 asset_device_group
 *
 * @author jiabo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_device_group")
public class AssetDeviceGroup extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分组ID
     */
    @TableId(value = "group_id")
    private Long groupId;

    /**
     * 父分组ID
     */
    private Long parentId;

    /**
     * 祖级列表
     */
    private String ancestors;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 分组类型(factory/area/line)
     */
    private String groupType;

    /**
     * 显示顺序
     */
    private Integer orderNum;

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

    /**
     * 子分组
     */
    @TableField(exist = false)
    private List<AssetDeviceGroup> children = new ArrayList<>();

}
