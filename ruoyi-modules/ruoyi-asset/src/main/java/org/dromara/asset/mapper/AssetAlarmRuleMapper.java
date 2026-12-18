package org.dromara.asset.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.dromara.asset.domain.AssetAlarmRule;
import org.dromara.asset.domain.vo.AssetAlarmRuleVo;
import org.dromara.common.mybatis.annotation.DataColumn;
import org.dromara.common.mybatis.annotation.DataPermission;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 设备告警规则 Mapper 接口
 *
 * @author jiabo
 */
public interface AssetAlarmRuleMapper extends BaseMapperPlus<AssetAlarmRule, AssetAlarmRuleVo> {

    /**
     * 分页查询告警规则VO列表并应用数据权限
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
    default <P extends IPage<AssetAlarmRuleVo>> P selectVoPage(IPage<AssetAlarmRule> page, Wrapper<AssetAlarmRule> wrapper) {
        return selectVoPage(page, wrapper, this.currentVoClass());
    }

    /**
     * 查询告警规则VO列表并应用数据权限
     *
     * @param wrapper 查询条件
     * @return 告警规则VO列表
     */
    @Override
    @DataPermission({
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    })
    default List<AssetAlarmRuleVo> selectVoList(Wrapper<AssetAlarmRule> wrapper) {
        return selectVoList(wrapper, this.currentVoClass());
    }

    /**
     * 按主键集合查询告警规则并应用数据权限
     *
     * @param idList 主键集合
     * @return 告警规则列表
     */
    @Override
    @DataPermission(value = {
        @DataColumn(key = "deptName", value = "create_dept"),
        @DataColumn(key = "userName", value = "create_by")
    }, joinStr = "AND")
    List<AssetAlarmRule> selectByIds(@Param(Constants.COLL) Collection<? extends Serializable> idList);

}
