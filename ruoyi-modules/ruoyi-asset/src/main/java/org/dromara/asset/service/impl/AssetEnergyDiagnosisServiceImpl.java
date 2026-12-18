package org.dromara.asset.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.AssetDeviceMetrics;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.mapper.AssetDeviceMetricsMapper;
import org.dromara.asset.service.IAssetEnergyDiagnosisService;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 设备能耗 AI 诊断 Service 实现
 *
 * @author jiabo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetEnergyDiagnosisServiceImpl implements IAssetEnergyDiagnosisService {

    /**
     * 能耗指标名
     */
    private static final String METRIC_POWER = "power";

    /**
     * 诊断取数时间窗口（天）
     */
    private static final int DIAGNOSE_DAYS = 7;

    private final ChatClient.Builder chatClientBuilder;
    private final AssetDeviceMapper deviceMapper;
    private final AssetDeviceMetricsMapper metricsMapper;

    @Override
    public String diagnose(String deviceSn) {
        // 1. 按 SN 查设备
        AssetDevice device = deviceMapper.selectOne(
            Wrappers.<AssetDevice>lambdaQuery().eq(AssetDevice::getDeviceSn, deviceSn));
        if (device == null) {
            throw new ServiceException("设备不存在：{}", deviceSn);
        }

        // 2. 查近 7 天能耗（power）明细
        LocalDateTime start = LocalDateTime.now().minusDays(DIAGNOSE_DAYS);
        List<AssetDeviceMetrics> metrics = metricsMapper.selectList(
            Wrappers.<AssetDeviceMetrics>lambdaQuery()
                .eq(AssetDeviceMetrics::getDeviceId, device.getDeviceId())
                .eq(AssetDeviceMetrics::getMetricName, METRIC_POWER)
                .ge(AssetDeviceMetrics::getCollectTime, start)
                .orderByAsc(AssetDeviceMetrics::getCollectTime));

        // 3. 序列化成结构化文本
        String curveText = buildCurveText(device, metrics);

        // 4. 调用模型生成诊断
        String result = chatClientBuilder.build()
            .prompt()
            .system("你是工业能耗分析专家，根据设备能耗数据判断是否存在异常模式，并给出节能建议。")
            .user(curveText)
            .call()
            .content();
        log.info("能耗诊断完成，设备 {}，输出长度 {}", deviceSn, result == null ? 0 : result.length());
        return result;
    }

    /**
     * 将明细数据压缩成按天统计的文本，控制喂给模型的 token 量。
     */
    private String buildCurveText(AssetDevice device, List<AssetDeviceMetrics> metrics) {
        StringBuilder sb = new StringBuilder();
        sb.append("设备名称：").append(device.getDeviceName())
            .append("，SN：").append(device.getDeviceSn()).append("\n");
        if (CollUtil.isEmpty(metrics)) {
            sb.append("该设备近 ").append(DIAGNOSE_DAYS).append(" 天无能耗（power）采集数据。");
            return sb.toString();
        }

        String unit = metrics.get(0).getUnit();
        sb.append("近 ").append(DIAGNOSE_DAYS).append(" 天能耗（power，单位：")
            .append(unit == null ? "-" : unit).append("）按天统计：\n");

        Map<LocalDate, List<AssetDeviceMetrics>> byDay = metrics.stream()
            .collect(Collectors.groupingBy(m -> m.getCollectTime().toLocalDate()));
        byDay.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                DoubleSummaryStatistics stats = entry.getValue().stream()
                    .map(AssetDeviceMetrics::getMetricValue)
                    .filter(Objects::nonNull)
                    .mapToDouble(BigDecimal::doubleValue)
                    .summaryStatistics();
                sb.append(entry.getKey())
                    .append("：平均 ").append(String.format("%.2f", stats.getAverage()))
                    .append("，峰值 ").append(String.format("%.2f", stats.getMax()))
                    .append("，谷值 ").append(String.format("%.2f", stats.getMin()))
                    .append("，采样 ").append(stats.getCount()).append(" 次\n");
            });
        sb.append("请分析以上能耗曲线是否存在异常（如突增、突降、夜间异常耗电、周期性波动等），并给出针对性节能建议。");
        return sb.toString();
    }
}
