package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.bo.AssetDeviceGroupBo;
import org.dromara.asset.domain.vo.AssetDeviceGroupVo;
import org.dromara.asset.service.IAssetDeviceGroupService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/deviceGroup")
public class AssetDeviceGroupController extends BaseController {

    private final IAssetDeviceGroupService assetDeviceGroupService;

    /** 查询分组树列表 */
    @SaCheckPermission("asset:group:list")
    @GetMapping("/list")
    public R<List<AssetDeviceGroupVo>> list(AssetDeviceGroupBo bo) {
        return R.ok(assetDeviceGroupService.queryList(bo));
    }

    /** 获取分组详细 */
    @SaCheckPermission("asset:group:query")
    @GetMapping("/{groupId}")
    public R<AssetDeviceGroupVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long groupId) {
        return R.ok(assetDeviceGroupService.queryById(groupId));
    }

    /** 新增分组 */
    @SaCheckPermission("asset:group:add")
    @Log(title = "设备分组", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping()
    public R<Void> add(@RequestBody AssetDeviceGroupBo bo) {
        ValidatorUtils.validate(bo, AddGroup.class);
        return toAjax(assetDeviceGroupService.insertByBo(bo));
    }

    /** 修改分组 */
    @SaCheckPermission("asset:group:edit")
    @Log(title = "设备分组", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AssetDeviceGroupBo bo) {
        return toAjax(assetDeviceGroupService.updateByBo(bo));
    }

    /** 删除分组 */
    @SaCheckPermission("asset:group:remove")
    @Log(title = "设备分组", businessType = BusinessType.DELETE)
    @DeleteMapping("/{groupIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] groupIds) {
        return toAjax(assetDeviceGroupService.deleteWithValidByIds(Arrays.asList(groupIds), true));
    }
}