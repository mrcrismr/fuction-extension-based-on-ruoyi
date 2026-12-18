package org.dromara.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.AssetAlarmRule;
import org.dromara.asset.domain.bo.AssetAlarmRuleBo;
import org.dromara.asset.domain.vo.AssetAlarmRuleVo;
import org.dromara.asset.mapper.AssetAlarmRuleMapper;
import org.dromara.asset.service.IAssetAlarmRuleService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 设备告警规则 Service 实现
 *
 * @author jiabo
 */
@RequiredArgsConstructor
@Service
public class AssetAlarmRuleServiceImpl implements IAssetAlarmRuleService {

    private final AssetAlarmRuleMapper assetAlarmRuleMapper;

    @Override
    public AssetAlarmRuleVo queryById(Long ruleId) {
        return assetAlarmRuleMapper.selectVoById(ruleId);
    }

    @Override
    public PageResult<AssetAlarmRuleVo> queryPageList(AssetAlarmRuleBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetAlarmRule> lqw = buildQueryWrapper(bo);
        Page<AssetAlarmRuleVo> result = assetAlarmRuleMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AssetAlarmRuleVo> queryList(AssetAlarmRuleBo bo) {
        return assetAlarmRuleMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<AssetAlarmRule> buildQueryWrapper(AssetAlarmRuleBo bo) {
        LambdaQueryWrapper<AssetAlarmRule> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getRuleName()), AssetAlarmRule::getRuleName, bo.getRuleName());
        lqw.eq(StringUtils.isNotBlank(bo.getDeviceType()), AssetAlarmRule::getDeviceType, bo.getDeviceType());
        lqw.eq(StringUtils.isNotBlank(bo.getMetricName()), AssetAlarmRule::getMetricName, bo.getMetricName());
        lqw.eq(StringUtils.isNotBlank(bo.getAlarmLevel()), AssetAlarmRule::getAlarmLevel, bo.getAlarmLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getEnabled()), AssetAlarmRule::getEnabled, bo.getEnabled());
        lqw.orderByDesc(AssetAlarmRule::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AssetAlarmRuleBo bo) {
        AssetAlarmRule add = MapstructUtils.convert(bo, AssetAlarmRule.class);
        return assetAlarmRuleMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(AssetAlarmRuleBo bo) {
        AssetAlarmRule update = MapstructUtils.convert(bo, AssetAlarmRule.class);
        return assetAlarmRuleMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<AssetAlarmRule> list = assetAlarmRuleMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return assetAlarmRuleMapper.deleteByIds(ids) > 0;
    }
}
