package org.dromara.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.bo.AssetWorkOrderBo;
import org.dromara.asset.domain.vo.AssetWorkOrderVo;
import org.dromara.asset.service.IAssetWorkOrderService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 告警升级工单 Controller
 *
 * <p>工单由紧急告警自动升级生成，本 Controller 仅暴露查询与导出，不提供手动增删改。</p>
 *
 * @author jiabo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/asset/workOrder")
public class AssetWorkOrderController extends BaseController {

    private final IAssetWorkOrderService assetWorkOrderService;

    /**
     * 查询工单列表
     */
    @SaCheckPermission("asset:approval:list")
    @GetMapping("/list")
    public R<PageResult<AssetWorkOrderVo>> list(AssetWorkOrderBo bo, PageQuery pageQuery) {
        return R.ok(assetWorkOrderService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出工单列表
     */
    @SaCheckPermission("workorder:approval:export")
    @Log(title = "工单", businessType = BusinessType.EXPORT)
    @RateLimiter(time = 60, count = 5, limitType = LimitType.IP)
    @PostMapping("/export")
    public void export(AssetWorkOrderBo bo, HttpServletResponse response) {
        List<AssetWorkOrderVo> list = assetWorkOrderService.queryList(bo);
        ExcelBuilder.of(list, AssetWorkOrderVo.class).sheetName("工单").toResponse(response);
    }

    /**
     * 获取工单详细信息
     */
    @SaCheckPermission("workorder:approval:query")
    @GetMapping("/{workOrderId}")
    public R<AssetWorkOrderVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long workOrderId) {
        return R.ok(assetWorkOrderService.queryById(workOrderId));
    }
}
