package org.dromara.asset.alarm;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * 告警规则比较符枚举
 *
 * <p>对应 asset_alarm_rule.operator 字段取值（gt/ge/lt/le/eq），
 * 提供指标值与阈值的比较能力。</p>
 *
 * @author jiabo
 */
public enum AlarmOperator {

    /** 大于 */
    GT("gt") {
        @Override
        public boolean test(BigDecimal value, BigDecimal threshold) {
            return value.compareTo(threshold) > 0;
        }
    },
    /** 大于等于 */
    GE("ge") {
        @Override
        public boolean test(BigDecimal value, BigDecimal threshold) {
            return value.compareTo(threshold) >= 0;
        }
    },
    /** 小于 */
    LT("lt") {
        @Override
        public boolean test(BigDecimal value, BigDecimal threshold) {
            return value.compareTo(threshold) < 0;
        }
    },
    /** 小于等于 */
    LE("le") {
        @Override
        public boolean test(BigDecimal value, BigDecimal threshold) {
            return value.compareTo(threshold) <= 0;
        }
    },
    /** 等于 */
    EQ("eq") {
        @Override
        public boolean test(BigDecimal value, BigDecimal threshold) {
            return value.compareTo(threshold) == 0;
        }
    };

    private final String code;

    AlarmOperator(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * 根据编码解析比较符，未匹配时返回 null
     *
     * @param code 比较符编码
     * @return 对应枚举，无匹配返回 null
     */
    public static AlarmOperator of(String code) {
        return Arrays.stream(values())
            .filter(op -> op.code.equalsIgnoreCase(code))
            .findFirst()
            .orElse(null);
    }

    /**
     * 判断指标值是否满足阈值条件
     *
     * @param value     指标值
     * @param threshold 告警阈值
     * @return 满足返回 true
     */
    public abstract boolean test(BigDecimal value, BigDecimal threshold);
}
