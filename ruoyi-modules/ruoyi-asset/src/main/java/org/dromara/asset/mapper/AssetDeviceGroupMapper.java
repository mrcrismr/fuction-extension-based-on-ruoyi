package org.dromara.asset.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetDeviceGroup;
import org.dromara.asset.domain.vo.AssetDeviceGroupVo;
import org.dromara.common.mybatis.annotation.DataColumn;
import org.dromara.common.mybatis.annotation.DataPermission;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 设备分组 Mapper
 *
 * @author jiabo
 */
public interface AssetDeviceGroupMapper extends BaseMapperPlus<AssetDeviceGroup, AssetDeviceGroupVo> {

    @Override
    @DataPermission({
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    })
    List<AssetDeviceGroup> selectList(@Param(Constants.WRAPPER) Wrapper<AssetDeviceGroup> wrapper);

    @Override
    @DataPermission(value = {
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    }, joinStr = "AND")
    List<AssetDeviceGroup> selectByIds(@Param(Constants.COLL) Collection<? extends Serializable> idList);
}
