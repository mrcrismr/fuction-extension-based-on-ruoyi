package org.dromara.asset.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.vo.AssetDeviceVo;
import org.dromara.common.mybatis.annotation.DataColumn;
import org.dromara.common.mybatis.annotation.DataPermission;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 设备台账Mapper接口
 *
 * @author jiabo
 */
public interface AssetDeviceMapper extends BaseMapperPlus<AssetDevice, AssetDeviceVo> {

    /**
     * 分页查询设备VO列表并应用数据权限
     *
     * @param page    分页对象
     * @param wrapper 查询条件
     * @return 分页结果
     */
    @Override
    @DataPermission({
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    })
    default <P extends IPage<AssetDeviceVo>> P selectVoPage(IPage<AssetDevice> page, Wrapper<AssetDevice> wrapper) {
        return selectVoPage(page, wrapper, this.currentVoClass());
    }

    /**
     * 查询设备VO列表并应用数据权限
     *
     * @param wrapper 查询条件
     * @return 设备VO列表
     */
    @Override
    @DataPermission({
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    })
    default List<AssetDeviceVo> selectVoList(Wrapper<AssetDevice> wrapper) {
        return selectVoList(wrapper, this.currentVoClass());
    }

    /**
     * 按主键集合查询设备并应用数据权限
     *
     * @param idList 主键集合
     * @return 设备列表
     */
    @Override
    @DataPermission(value = {
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    }, joinStr = "AND")
    List<AssetDevice> selectByIds(@Param(Constants.COLL) Collection<? extends Serializable> idList);

}
