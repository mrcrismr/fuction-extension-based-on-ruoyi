package org.dromara.asset.service;

/**
 * 设备能耗 AI 诊断 Service
 *
 * @author jiabo
 */
public interface IAssetEnergyDiagnosisService {

    /**
     * 对指定设备近 7 天能耗数据做 AI 诊断，返回异常分析与节能建议。
     *
     * @param deviceSn 设备 SN
     * @return 模型输出的诊断文本
     */
    String diagnose(String deviceSn);
}
