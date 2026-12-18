package org.dromara.asset.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.asset.domain.AssetAlarm;
import org.dromara.asset.domain.AssetDevice;
import org.dromara.asset.domain.bo.AssetAlarmBo;
import org.dromara.asset.domain.vo.AssetAlarmVo;
import org.dromara.asset.mapper.AssetAlarmMapper;
import org.dromara.asset.mapper.AssetDeviceMapper;
import org.dromara.asset.service.IAssetAlarmService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 告警记录 Service 实现
 *
 * @author jiabo
 */
@RequiredArgsConstructor
@Service
public class AssetAlarmServiceImpl implements IAssetAlarmService {

    private final AssetAlarmMapper baseMapper;
    private final AssetDeviceMapper assetDeviceMapper;

    @Override
    public AssetAlarmVo queryById(Long alarmId) {
        AssetAlarmVo vo = baseMapper.selectVoById(alarmId);
        if (vo != null) {
            fillDeviceInfo(List.of(vo));
        }
        return vo;
    }

    @Override
    public PageResult<AssetAlarmVo> queryPageList(AssetAlarmBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetAlarm> lqw = buildQueryWrapper(bo);
        applyDeviceSnFilter(lqw, bo.getDeviceSn());
        Page<AssetAlarmVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        fillDeviceInfo(result.getRecords());
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AssetAlarmVo> queryList(AssetAlarmBo bo) {
        LambdaQueryWrapper<AssetAlarm> lqw = buildQueryWrapper(bo);
        applyDeviceSnFilter(lqw, bo.getDeviceSn());
        List<AssetAlarmVo> list = baseMapper.selectVoList(lqw);
        fillDeviceInfo(list);
        return list;
    }

    @Override
    public Boolean handle(Long alarmId, String remark) {
        return finish(alarmId, "2", remark);
    }

    @Override
    public Boolean ignore(Long alarmId, String remark) {
        return finish(alarmId, "3", remark);
    }

    /**
     * 完结告警（处理/忽略）
     */
    private Boolean finish(Long alarmId, String status, String remark) {
        AssetAlarm alarm = baseMapper.selectById(alarmId);
        if (alarm == null) {
            throw new ServiceException("告警记录不存在");
        }
        if (!"0".equals(alarm.getStatus()) && !"1".equals(alarm.getStatus())) {
            throw new ServiceException("该告警已完结，请勿重复操作");
        }
        alarm.setStatus(status);
        alarm.setResolveTime(LocalDateTime.now());
        alarm.setHandler(LoginHelper.getUserId());
        if (StringUtils.isNotBlank(remark)) {
            alarm.setRemark(remark);
        }
        return baseMapper.updateById(alarm) > 0;
    }

    private LambdaQueryWrapper<AssetAlarm> buildQueryWrapper(AssetAlarmBo bo) {
        LambdaQueryWrapper<AssetAlarm> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDeviceId() != null, AssetAlarm::getDeviceId, bo.getDeviceId());
        lqw.eq(StringUtils.isNotBlank(bo.getAlarmType()), AssetAlarm::getAlarmType, bo.getAlarmType());
        lqw.eq(StringUtils.isNotBlank(bo.getAlarmLevel()), AssetAlarm::getAlarmLevel, bo.getAlarmLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), AssetAlarm::getStatus, bo.getStatus());
        lqw.ge(bo.getBeginTime() != null, AssetAlarm::getAlarmTime, bo.getBeginTime());
        lqw.le(bo.getEndTime() != null, AssetAlarm::getAlarmTime, bo.getEndTime());
        lqw.orderByDesc(AssetAlarm::getAlarmTime);
        return lqw;
    }

    /**
     * 按设备SN过滤（先查设备ID，避免联表）
     */
    private void applyDeviceSnFilter(LambdaQueryWrapper<AssetAlarm> lqw, String deviceSn) {
        if (StringUtils.isBlank(deviceSn)) {
            return;
        }
        List<Object> deviceIds = assetDeviceMapper.selectObjs(Wrappers.<AssetDevice>lambdaQuery()
            .select(AssetDevice::getDeviceId)
            .like(AssetDevice::getDeviceSn, deviceSn));
        if (CollUtil.isEmpty(deviceIds)) {
            lqw.apply("1 = 0");
            return;
        }
        lqw.in(AssetAlarm::getDeviceId, deviceIds.stream().map(Convert::toLong).toList());
    }

    /**
     * 回填设备SN与名称
     */
    private void fillDeviceInfo(List<AssetAlarmVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> deviceIds = list.stream()
            .map(AssetAlarmVo::getDeviceId)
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
