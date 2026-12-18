package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.bo.AssetFirmwareBo;
import org.dromara.asset.domain.vo.AssetFirmwareVo;
import org.dromara.asset.service.IAssetFirmwareService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.core.validate.QueryGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/firmware")
public class AssetFirmwareController extends BaseController {

    private final IAssetFirmwareService assetFirmwareService;

    @SaCheckPermission("asset:firmware:list")
    @GetMapping("/list")
    public R<PageResult<AssetFirmwareVo>> list(@Validated(QueryGroup.class) AssetFirmwareBo bo, PageQuery pageQuery) {
        return R.ok(assetFirmwareService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("asset:firmware:export")
    @Log(title = "固件版本", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@Validated AssetFirmwareBo bo, HttpServletResponse response) {
        List<AssetFirmwareVo> list = assetFirmwareService.queryList(bo);
        ExcelBuilder.of(list, AssetFirmwareVo.class).sheetName("固件版本").toResponse(response);
    }

    @SaCheckPermission("asset:firmware:query")
    @GetMapping("/{firmwareId}")
    public R<AssetFirmwareVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long firmwareId) {
        return R.ok(assetFirmwareService.queryById(firmwareId));
    }

    @SaCheckPermission("asset:firmware:add")
    @Log(title = "固件版本", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping()
    public R<Void> add(@RequestBody AssetFirmwareBo bo) {
        ValidatorUtils.validate(bo, AddGroup.class);
        return toAjax(assetFirmwareService.insertByBo(bo));
    }

    @SaCheckPermission("asset:firmware:edit")
    @Log(title = "固件版本", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AssetFirmwareBo bo) {
        return toAjax(assetFirmwareService.updateByBo(bo));
    }

    @SaCheckPermission("asset:firmware:remove")
    @Log(title = "固件版本", businessType = BusinessType.DELETE)
    @DeleteMapping("/{firmwareIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] firmwareIds) {
        return toAjax(assetFirmwareService.deleteWithValidByIds(Arrays.asList(firmwareIds), true));
    }
}