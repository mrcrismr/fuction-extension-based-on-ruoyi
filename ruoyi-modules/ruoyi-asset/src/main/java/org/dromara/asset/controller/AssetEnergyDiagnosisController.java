package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.service.IAssetEnergyDiagnosisService;
import org.dromara.common.core.domain.R;
import org.dromara.common.redis.annotation.RateLimiter;
import org.dromara.common.redis.enums.LimitType;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设备能耗 AI 诊断 Controller
 *
 * @author jiabo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/energy")
public class AssetEnergyDiagnosisController extends BaseController {

    private final IAssetEnergyDiagnosisService diagnosisService;

    /**
     * 能耗诊断：喂入设备近 7 天能耗数据，返回模型异常分析与节能建议
     */
    @SaCheckPermission("asset:energy:diagnose")
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    @GetMapping("/diagnose/{deviceSn}")
    public R<String> diagnose(@NotBlank(message = "设备SN不能为空") @PathVariable String deviceSn) {
        return R.data(diagnosisService.diagnose(deviceSn));
    }
}
