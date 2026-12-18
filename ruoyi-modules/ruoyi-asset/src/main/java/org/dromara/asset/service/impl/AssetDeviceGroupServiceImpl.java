package org.dromara.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.AssetDeviceGroup;
import org.dromara.asset.domain.bo.AssetDeviceGroupBo;
import org.dromara.asset.domain.vo.AssetDeviceGroupVo;
import org.dromara.asset.mapper.AssetDeviceGroupMapper;
import org.dromara.asset.service.IAssetDeviceGroupService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor 
@Service 
public class AssetDeviceGroupServiceImpl implements IAssetDeviceGroupService{
    private final AssetDeviceGroupMapper assetDeviceGroupMapper;

    @Override 
    public AssetDeviceGroupVo queryById(Long groupId){
        return assetDeviceGroupMapper.selectVoById(groupId);
    }

    @Override 
    public List<AssetDeviceGroupVo> queryList(AssetDeviceGroupBo bo){
          // 1. 查出全部分组（带数据权限）
          LambdaQueryWrapper<AssetDeviceGroup> lqw = buildQueryWrapper(bo);
          List<AssetDeviceGroupVo> list = assetDeviceGroupMapper.selectVoList (lqw);
          // 2. 组装树：找出根节点(parentId==0)，递归挂 children
         return buildTree(list);


    }
     private LambdaQueryWrapper<AssetDeviceGroup> buildQueryWrapper(AssetDeviceGroupBo bo) {
        LambdaQueryWrapper<AssetDeviceGroup> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getGroupName()), AssetDeviceGroup::getGroupName, bo.getGroupName());
        lqw.eq(StringUtils.isNotBlank(bo.getGroupType()), AssetDeviceGroup::getGroupType, bo.getGroupType());
        lqw.orderByAsc(AssetDeviceGroup::getOrderNum);
        return lqw;
    }

    /** 平铺列表 → 树结构 */
    private List<AssetDeviceGroupVo> buildTree(List<AssetDeviceGroupVo> list) {
        List<AssetDeviceGroupVo> roots = new ArrayList<>();
        for (AssetDeviceGroupVo node : list) {
            if (node.getParentId() == null || node.getParentId() == 0L) {
                roots.add(node);
            }
        }
        for (AssetDeviceGroupVo root : roots) {
            root.setChildren(findChildren(root.getGroupId(), list));
        }
        return roots;
    }

    private List<AssetDeviceGroupVo> findChildren(Long parentId, List<AssetDeviceGroupVo> all) {
        List<AssetDeviceGroupVo> children = all.stream()
            .filter(n -> parentId.equals(n.getParentId()))
            .collect(Collectors.toList());
        for (AssetDeviceGroupVo child : children) {
            child.setChildren(findChildren(child.getGroupId(), all));
        }
        return children.isEmpty() ? null : children;
    }

    @Override
    public Boolean insertByBo(AssetDeviceGroupBo bo) {
        AssetDeviceGroup add = MapstructUtils.convert(bo, AssetDeviceGroup.class);
        // 维护 ancestors 祖级链
        if (bo.getParentId() != null && bo.getParentId() != 0L) {
            AssetDeviceGroup parent = assetDeviceGroupMapper.selectById(bo.getParentId());
            if (parent == null) {
                throw new ServiceException("父分组不存在");
            }
            add.setAncestors(parent.getAncestors() + "," + parent.getGroupId());
        } else {
            add.setAncestors("0");
        }
        return assetDeviceGroupMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(AssetDeviceGroupBo bo) {
        AssetDeviceGroup update = MapstructUtils.convert(bo, AssetDeviceGroup.class);
        return assetDeviceGroupMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        // 删除前校验是否存在子分组
        for (Long id : ids) {
            LambdaQueryWrapper<AssetDeviceGroup> lqw = Wrappers.lambdaQuery();
            lqw.eq(AssetDeviceGroup::getParentId, id);
            if (assetDeviceGroupMapper.exists(lqw)) {
                throw new ServiceException("存在子分组，不允许删除");
            }
        }
        return assetDeviceGroupMapper.deleteByIds(ids) > 0;
    }

}
