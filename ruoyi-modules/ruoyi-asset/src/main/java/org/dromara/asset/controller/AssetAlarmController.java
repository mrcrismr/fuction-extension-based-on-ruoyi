package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.bo.AssetAlarmBo;
import org.dromara.asset.domain.vo.AssetAlarmVo;
import org.dromara.asset.service.IAssetAlarmService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RateLimiter;
import org.dromara.common.redis.enums.LimitType;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 告警记录 Controller
 *
 * @author jiabo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/alarm")
public class AssetAlarmController extends BaseController {

    private final IAssetAlarmService assetAlarmService;

    /**
     * 查询告警记录列表
     */
    @SaCheckPermission("asset:alarm:list")
    @GetMapping("/list")
    public R<PageResult<AssetAlarmVo>> list(AssetAlarmBo bo, PageQuery pageQuery) {
        return R.ok(assetAlarmService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出告警记录列表
     */
    @SaCheckPermission("asset:alarm:export")
    @Log(title = "告警记录", businessType = BusinessType.EXPORT)
    @RateLimiter(time = 60, count = 5, limitType = LimitType.IP)
    @PostMapping("/export")
    public void export(AssetAlarmBo bo, HttpServletResponse response) {
        List<AssetAlarmVo> list = assetAlarmService.queryList(bo);
        ExcelBuilder.of(list, AssetAlarmVo.class).sheetName("告警记录").toResponse(response);
    }

    /**
     * 获取告警记录详细信息
     */
    @SaCheckPermission("asset:alarm:query")
    @GetMapping("/{alarmId}")
    public R<AssetAlarmVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long alarmId) {
        return R.ok(assetAlarmService.queryById(alarmId));
    }

    /**
     * 处理告警
     */
    @SaCheckPermission("asset:alarm:edit")
    @Log(title = "告警处理", businessType = BusinessType.UPDATE)
    @PutMapping("/handle/{alarmId}")
    public R<Void> handle(@NotNull(message = "主键不能为空") @PathVariable Long alarmId,
                          @RequestParam(required = false) String remark) {
        return toAjax(assetAlarmService.handle(alarmId, remark));
    }

    /**
     * 忽略告警
     */
    @SaCheckPermission("asset:alarm:edit")
    @Log(title = "告警忽略", businessType = BusinessType.UPDATE)
    @PutMapping("/ignore/{alarmId}")
    public R<Void> ignore(@NotNull(message = "主键不能为空") @PathVariable Long alarmId,
                          @RequestParam(required = false) String remark) {
        return toAjax(assetAlarmService.ignore(alarmId, remark));
    }
}
