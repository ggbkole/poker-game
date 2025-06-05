package org.jeecg.modules.GisSystem.enums;

/**
 * ESRI空间单位枚举
 * @author 13603
 */
public enum EsriSRUnit {

    /**
     * 米
     */
    METER("esriSRUnit_Meter", "米", 1.0),
    /**
     * 千米 or 公里
     */
    KILOMETER("esriSRUnit_Kilometer", "公里", 1000.0),
    /**
     * 英尺
     */
    FOOT("esriSRUnit_Foot", "英尺", 0.3048),
    /**
     * 英里
     */
    MILE("esriSRUnit_StatuteMile", "英里", 1609.344),

    // 中国常用
    /**
     * 厘米
     */
    CENTIMETER("esriSRUnit_Centimeter", "厘米", 0.01),
    /**
     * 毫米
     */
    MILLIMETER("esriSRUnit_Millimeter", "毫米", 0.001);

    private final String code;
    private final String description;
    /**
     * 转换为米的系数
     */
    private final double toMeters;

    EsriSRUnit(String code, String description, double toMeters) {
        this.code = code;
        this.description = description;
        this.toMeters = toMeters;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public double getToMeters() {
        return toMeters;
    }

    public static EsriSRUnit fromCode(String code) {
        for (EsriSRUnit unit : values()) {
            if (unit.getCode().equals(code)) {
                return unit;
            }
        }
        throw new IllegalArgumentException("未知的空间单位: " + code);
    }
}
