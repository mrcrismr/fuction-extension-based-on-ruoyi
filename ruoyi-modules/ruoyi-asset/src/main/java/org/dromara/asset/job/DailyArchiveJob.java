package org.dromara.asset.job;

import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.model.dto.ExecuteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.service.IAssetDeviceMetricsAggregateService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日归档任务（SnailJob）
 *
 * <p>聚合上一个完整自然日的小时数据到日聚合表，并清理 30 天前的明细数据（冷热分层）。
 * 调度 cron 在 SnailJob 控制台配置（建议每日凌晨执行，如 00:05）。</p>
 *
 * @author jiabo
 */
@Slf4j
@Component
@RequiredArgsConstructor
@JobExecutor(name = "dailyArchiveJob")
public class DailyArchiveJob {

    private final IAssetDeviceMetricsAggregateService aggregateService;

    /**
     * 执行日归档。
     *
     * @param jobArgs 任务参数
     * @return 执行结果
     */
    public ExecuteResult jobExecute(JobArgs jobArgs) {
        // 1. 聚合上一个完整自然日（[昨天 00:00, 今天 00:00)）
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDateTime dayStart = yesterday.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        int dayCount = aggregateService.aggregateDay(dayStart, dayEnd);

        // 2. 清理 30 天前的明细数据
        LocalDateTime threshold = LocalDateTime.now().minusDays(30);
        int cleanCount = aggregateService.cleanExpiredDetail(threshold);

        return ExecuteResult.success("日归档完成，聚合 " + dayCount + " 组，清理明细 " + cleanCount + " 行");
    }
}
