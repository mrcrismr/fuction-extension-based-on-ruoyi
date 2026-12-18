package org.dromara.asset.job;

import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.model.dto.ExecuteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.service.IAssetDeviceMetricsAggregateService;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 小时聚合任务（SnailJob）
 *
 * <p>聚合上一个完整整点小时窗口的明细数据，覆盖写小时聚合表。
 * 调度 cron 在 SnailJob 控制台配置（建议每小时第 1 分钟执行）。</p>
 *
 * @author jiabo
 */
@Slf4j
@Component
@RequiredArgsConstructor
@JobExecutor(name = "hourlyAggregateJob")
public class HourlyAggregateJob {

    private final IAssetDeviceMetricsAggregateService aggregateService;

    /**
     * 执行小时聚合。
     *
     * @param jobArgs 任务参数
     * @return 执行结果
     */
    public ExecuteResult jobExecute(JobArgs jobArgs) {
        LocalDateTime end = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        LocalDateTime start = end.minusHours(1);
        int count = aggregateService.aggregateHour(start, end);
        return ExecuteResult.success("小时聚合完成，窗口 " + start + " ~ " + end + "，共 " + count + " 组");
    }
}
