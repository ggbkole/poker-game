package org.jeecg.modules.ztSystem.enums;

/**
 * 假期枚举类
 * @author 13603
 */
public enum HolidayEnum {

    /**
     * 法定的假期（放假）
     * 1. 法定的假期（注意法定假期有可能你理解有问题，比如国庆的法定假期只有3天 中秋法定假期只有1天）
     * 国庆的7天是（法定假期+周末双休+调休+补班）共同作用的结果
     */
    STATUTORY_HOLI_DAY,
    /**
     * 调休（放假）
     */
    TX_DAY,
    /**
     * 补班（上班）
     */
    BAD_DAY,

    /**
     * 周六
     */
    SATURDAY,
    /**
     * 周日
     */
    SUNDAY;
}
