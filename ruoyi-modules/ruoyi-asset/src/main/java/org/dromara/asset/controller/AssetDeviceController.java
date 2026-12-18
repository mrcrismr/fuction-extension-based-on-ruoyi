package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.alarm.AssetAlarmRuleMatcher;
import org.dromara.asset.domain.bo.AssetDeviceBo;
import org.dromara.asset.domain.vo.AssetDeviceVo;
import org.dromara.asset.service.IAssetRealtimeDataService;
import org.dromara.asset.service.IAssetDeviceService;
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
import java.util.Map;

/**
 * 设备台账 Controller
 *
 * @author jiabo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/device")
public class AssetDeviceController extends BaseController {

    private final IAssetDeviceService assetDeviceService;
    private final IAssetRealtimeDataService assetRealtimeDataService;
    private final AssetAlarmRuleMatcher alarmRuleMatcher;


    /**
     * 查询设备台账列表
     */
    @SaCheckPermission("asset:device:list")
    @GetMapping("/list")
    public R<PageResult<AssetDeviceVo>> list(@Validated(QueryGroup.class) AssetDeviceBo bo, PageQuery pageQuery) {
        return R.ok(assetDeviceService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出设备台账列表
     */
    @SaCheckPermission("asset:device:export")
    @Log(title = "设备台账", businessType = BusinessType.EXPORT)
    @RateLimiter(time = 60, count = 5, limitType = LimitType.IP)
    @PostMapping("/export")
    public void export(@Validated AssetDeviceBo bo, HttpServletResponse response) {
        List<AssetDeviceVo> list = assetDeviceService.queryList(bo);
        ExcelBuilder.of(list, AssetDeviceVo.class).sheetName("设备台账").toResponse(response);
    }

    /**
     * 获取设备台账详细信息
     */
    @SaCheckPermission("asset:device:query")
    @GetMapping("/{deviceId}")
    public R<AssetDeviceVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long deviceId) {
        return R.ok(assetDeviceService.queryById(deviceId));
    }
        /**
     * 查询设备实时数据（从 Redis HASH 读取，不查数据库）
     */
    @SaCheckPermission("asset:device:query")
    @RateLimiter(time = 60, count = 30, limitType = LimitType.IP)
    @GetMapping("/realtime/{deviceSn}")
    public R<Map<String,Object>> getRealtimeData(@NotBlank(message = "设备SN不能为空") @PathVariable String deviceSn){
        return R.ok(assetRealtimeDataService.getRealtimeData(deviceSn));
    }
    /**
     * 上报设备实时数据（无 MQTT 时的验证入口，模拟设备上报）
     */
    @SaCheckPermission("asset:device:edit")
    @PostMapping("/realtime/{deviceSn}")
    public R<Void> reportRealtimeData(@NotBlank(message = "设备SN不能为空") @PathVariable String deviceSn,
                                      @RequestBody Map<String, Object> metrics) {
        assetRealtimeDataService.saveRealtimeData(deviceSn, metrics);
        alarmRuleMatcher.match(deviceSn, metrics);
        return R.ok();
    }
    /**
     * 新增设备台账
     */
    @SaCheckPermission("asset:device:add")
    @Log(title = "设备台账", businessType = BusinessType.INSERT)
    @RateLimiter(key = "#bo.deviceSn", time = 60, count = 10, limitType = LimitType.IP)
    @RepeatSubmit
    @PostMapping()
    public R<Void> add(@RequestBody AssetDeviceBo bo) {
        ValidatorUtils.validate(bo, AddGroup.class);
        return toAjax(assetDeviceService.insertByBo(bo));
    }

    /**
     * 修改设备台账
     */
    @SaCheckPermission("asset:device:edit")
    @Log(title = "设备台账", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AssetDeviceBo bo) {
        return toAjax(assetDeviceService.updateByBo(bo));
    }

    /**
     * 删除设备台账
     */
    @SaCheckPermission("asset:device:remove")
    @Log(title = "设备台账", businessType = BusinessType.DELETE)
    @DeleteMapping("/{deviceIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] deviceIds) {
        return toAjax(assetDeviceService.deleteWithValidByIds(Arrays.asList(deviceIds), true));
    }
}
