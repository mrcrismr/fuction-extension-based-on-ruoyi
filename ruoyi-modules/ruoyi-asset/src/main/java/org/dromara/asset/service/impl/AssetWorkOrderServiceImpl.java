package org.dromara.asset.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.asset.constant.AssetRedisKeys;
import org.dromara.asset.domain.AssetAlarm;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.AssetWorkOrder;
import org.dromara.asset.domain.bo.AssetWorkOrderBo;
import org.dromara.asset.domain.vo.AssetWorkOrderVo;
import org.dromara.asset.mapper.AssetAlarmMapper;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.mapper.AssetWorkOrderMapper;
import org.dromara.asset.service.IAssetWorkOrderService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.enums.BusinessStatusEnum;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.utils.CacheUtils;
import org.dromara.workflow.api.WorkflowService;
import org.dromara.workflow.api.domain.StartProcessDTO;
import org.dromara.workflow.api.event.ProcessEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 告警升级工单 Service 实现
 *
 * <p>负责「紧急(4)」告警自动落工单并发起 warm-flow 审批流程，以及监听流程事件回写状态。</p>
 *
 * @author jiabo
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AssetWorkOrderServiceImpl implements IAssetWorkOrderService {

    private final AssetWorkOrderMapper baseMapper;
    private final AssetDeviceMapper assetDeviceMapper;
    private final AssetAlarmMapper assetAlarmMapper;
    private final WorkflowService workflowService;

    @Override
    public AssetWorkOrderVo queryById(Long workOrderId) {
        AssetWorkOrderVo vo = baseMapper.selectVoById(workOrderId);
        if (vo != null) {
            fillDeviceInfo(List.of(vo));
        }
        return vo;
    }

    @Override
    public PageResult<AssetWorkOrderVo> queryPageList(AssetWorkOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetWorkOrder> lqw = buildQueryWrapper(bo);
        Page<AssetWorkOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        fillDeviceInfo(result.getRecords());
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AssetWorkOrderVo> queryList(AssetWorkOrderBo bo) {
        List<AssetWorkOrderVo> list = baseMapper.selectVoList(buildQueryWrapper(bo));
        fillDeviceInfo(list);
        return list;
    }

    private LambdaQueryWrapper<AssetWorkOrder> buildQueryWrapper(AssetWorkOrderBo bo) {
        LambdaQueryWrapper<AssetWorkOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDeviceId() != null, AssetWorkOrder::getDeviceId, bo.getDeviceId());
        lqw.eq(bo.getAlarmId() != null, AssetWorkOrder::getAlarmId, bo.getAlarmId());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), AssetWorkOrder::getStatus, bo.getStatus());
        lqw.orderByDesc(AssetWorkOrder::getCreateTime);
        return lqw;
    }

    /**
     * 告警升级为工单并发起审批流程
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void escalateToWorkOrder(AssetAlarm alarm) {
        AssetWorkOrder order = new AssetWorkOrder();
        order.setDeviceId(alarm.getDeviceId());
        order.setAlarmId(alarm.getAlarmId());
        order.setTitle("设备告警处理工单");
        order.setStatus(BusinessStatusEnum.DRAFT.getStatus());
        baseMapper.insert(order);

        StartProcessDTO startProcess = new StartProcessDTO();
        startProcess.setBusinessId(order.getWorkOrderId().toString());
        startProcess.setFlowCode("alarmRepair");
        Map<String, Object> variables = new HashMap<>(8);
        // 后端自动发起，无登录态，忽略办理权限校验
        variables.put("ignore", true);
        variables.put("alarmLevel", alarm.getAlarmLevel());
        variables.put("deviceId", alarm.getDeviceId());
        startProcess.setVariables(variables);
        // 如需指定首节点办理人，可 startProcess.setHandler("0")

        if (!workflowService.startCompleteTask(startProcess)) {
            throw new ServiceException("告警工单流程发起异常");
        }
    }

    /**
     * 流程状态回写：监听 alarmRepair 流程事件
     */
    @EventListener(condition = "#processEvent.flowCode.startsWith('alarm')")
    public void processHandler(ProcessEvent processEvent) {
        if (StringUtils.isBlank(processEvent.getBusinessId())) {
            return;
        }
        AssetWorkOrder order = baseMapper.selectById(Convert.toLong(processEvent.getBusinessId()));
        if (order == null) {
            return;
        }
        order.setStatus(processEvent.getStatus());
        if (order.getInstanceId() == null) {
            order.setInstanceId(processEvent.getInstanceId());
        }
        // 流程完成：回写告警为已处理，恢复设备在线
        if (BusinessStatusEnum.FINISH.getStatus().equals(processEvent.getStatus())) {
            completeAlarm(order.getAlarmId(), order.getDeviceId());
        }
        baseMapper.updateById(order);
    }

    /**
     * 流程完成后联动：告警置「已处理」，设备恢复「在线」
     */
    private void completeAlarm(Long alarmId, Long deviceId) {
        if (alarmId != null) {
            assetAlarmMapper.update(null, Wrappers.<AssetAlarm>lambdaUpdate()
                .eq(AssetAlarm::getAlarmId, alarmId)
                .set(AssetAlarm::getStatus, "2")
                .set(AssetAlarm::getResolveTime, LocalDateTime.now()));
        }
        if (deviceId != null) {
            assetDeviceMapper.update(null, Wrappers.<AssetDevice>lambdaUpdate()
                .eq(AssetDevice::getDeviceId, deviceId)
                .set(AssetDevice::getStatus, "1"));
            CacheUtils.evict(AssetRedisKeys.ASSET_DEVICE_CACHE, deviceId);
        }
    }

    /**
     * 回填设备SN与名称
     */
    private void fillDeviceInfo(List<AssetWorkOrderVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> deviceIds = list.stream()
            .map(AssetWorkOrderVo::getDeviceId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (CollUtil.isEmpty(deviceIds)) {
            return;
        }
        Map<Long, AssetDevice> deviceMap = assetDeviceMapper.selectByIds(deviceIds).stream()
            .collect(Collectors.toMap(AssetDevice::getDeviceId, Function.identity(), (a, b) -> a));
        list.forEach(vo -> {
            AssetDevice device = deviceMap.get(vo.getDeviceId());
            if (device != null) {
                vo.setDeviceSn(device.getDeviceSn());
                vo.setDeviceName(device.getDeviceName());
            }
        });
    }
}
