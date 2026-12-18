package org.dromara.asset.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetAlarm;
import org.dromara.asset.domain.vo.AssetAlarmVo;
import org.dromara.common.mybatis.annotation.DataColumn;
import org.dromara.common.mybatis.annotation.DataPermission;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 告警记录Mapper接口
 *
 * @author jiabo
 */
public interface AssetAlarmMapper extends BaseMapperPlus<AssetAlarm, AssetAlarmVo> {

    /**
     * 分页查询告警VO列表并应用数据权限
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
    default <P extends IPage<AssetAlarmVo>> P selectVoPage(IPage<AssetAlarm> page, Wrapper<AssetAlarm> wrapper) {
        return selectVoPage(page, wrapper, this.currentVoClass());
    }

    /**
     * 查询告警VO列表并应用数据权限
     *
     * @param wrapper 查询条件
     * @return 告警VO列表
     */
    @Override
    @DataPermission({
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    })
    default List<AssetAlarmVo> selectVoList(Wrapper<AssetAlarm> wrapper) {
        return selectVoList(wrapper, this.currentVoClass());
    }

    /**
     * 按主键集合查询告警并应用数据权限
     *
     * @param idList 主键集合
     * @return 告警列表
     */
    @Override
    @DataPermission(value = {
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    }, joinStr = "AND")
    List<AssetAlarm> selectByIds(@Param(Constants.COLL) Collection<? extends Serializable> idList);

}
