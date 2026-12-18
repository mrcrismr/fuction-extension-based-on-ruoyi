package org.dromara.asset.service;

import org.dromara.asset.domain.bo.AssetAlarmRuleBo;
import org.dromara.asset.domain.vo.AssetAlarmRuleVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 设备告警规则 Service 接口
 *
 * @author jiabo
 */
public interface IAssetAlarmRuleService {

    AssetAlarmRuleVo queryById(Long ruleId);

    PageResult<AssetAlarmRuleVo> queryPageList(AssetAlarmRuleBo bo, PageQuery pageQuery);

    List<AssetAlarmRuleVo> queryList(AssetAlarmRuleBo bo);

    Boolean insertByBo(AssetAlarmRuleBo bo);

    Boolean updateByBo(AssetAlarmRuleBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
