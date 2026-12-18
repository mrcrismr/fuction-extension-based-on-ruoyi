package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.bo.AssetAlarmRuleBo;
import org.dromara.asset.domain.vo.AssetAlarmRuleVo;
import org.dromara.asset.service.IAssetAlarmRuleService;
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
import org.dromara.common.redis.annotation.RateLimiter;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.redis.enums.LimitType;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 设备告警规则 Controller
 *
 * @author jiabo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/alarmRule")
public class AssetAlarmRuleController extends BaseController {

    private final IAssetAlarmRuleService assetAlarmRuleService;

    /**
     * 查询告警规则列表
     */
    @SaCheckPermission("asset:alarmRule:list")
    @GetMapping("/list")
    public R<PageResult<AssetAlarmRuleVo>> list(@Validated(QueryGroup.class) AssetAlarmRuleBo bo, PageQuery pageQuery) {
        return R.ok(assetAlarmRuleService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出告警规则列表
     */
    @SaCheckPermission("asset:alarmRule:export")
    @Log(title = "告警规则", businessType = BusinessType.EXPORT)
    @RateLimiter(time = 60, count = 5, limitType = LimitType.IP)
    @PostMapping("/export")
    public void export(@Validated AssetAlarmRuleBo bo, HttpServletResponse response) {
        List<AssetAlarmRuleVo> list = assetAlarmRuleService.queryList(bo);
        ExcelBuilder.of(list, AssetAlarmRuleVo.class).sheetName("告警规则").toResponse(response);
    }

    /**
     * 获取告警规则详细信息
     */
    @SaCheckPermission("asset:alarmRule:query")
    @GetMapping("/{ruleId}")
    public R<AssetAlarmRuleVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long ruleId) {
        return R.ok(assetAlarmRuleService.queryById(ruleId));
    }

    /**
     * 新增告警规则
     */
    @SaCheckPermission("asset:alarmRule:add")
    @Log(title = "告警规则", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping()
    public R<Void> add(@RequestBody AssetAlarmRuleBo bo) {
        ValidatorUtils.validate(bo, AddGroup.class);
        return toAjax(assetAlarmRuleService.insertByBo(bo));
    }

    /**
     * 修改告警规则
     */
    @SaCheckPermission("asset:alarmRule:edit")
    @Log(title = "告警规则", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AssetAlarmRuleBo bo) {
        return toAjax(assetAlarmRuleService.updateByBo(bo));
    }

    /**
     * 删除告警规则
     */
    @SaCheckPermission("asset:alarmRule:remove")
    @Log(title = "告警规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ruleIds) {
        return toAjax(assetAlarmRuleService.deleteWithValidByIds(Arrays.asList(ruleIds), true));
    }
}
