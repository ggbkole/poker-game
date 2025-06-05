package org.jeecg.modules.GisSystem.enums;

/**
 * ESRI（Environmental Systems Research Institute）的几何类型
 * @author 13603
 */
public enum EsriGeometryType {

    /**
     * 点
     */
    POINT("esriGeometryPoint", "点"),
    /**
     * 多点
     */
    MULTIPOINT("esriGeometryMultipoint", "多点"),
    /**
     * 线
     */
    POLYLINE("esriGeometryPolyline", "线"),
    /**
     * 面
     */
    POLYGON("esriGeometryPolygon", "面"),
    /**
     * 矩形范围
     */
    ENVELOPE("esriGeometryEnvelope", "矩形范围"),
    /**
     * 圆
     */
    CIRCLE("esriGeometryCircle", "圆"),
    /**
     * 范围
     */
    EXTENT("esriGeometryExtent", "范围"),
    /**
     * 环
     */
    RING("esriGeometryRing", "环"),
    /**
     * 路径
     */
    PATH("esriGeometryPath", "路径"),
    /**
     * 任意类型
     */
    ANY("esriGeometryAny", "任意类型");

    private final String code;
    private final String description;

    EsriGeometryType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 获取code
     * @return
     */
    public String getCode() {
        return code;
    }

    /**
     * 描述
     * @return
     */
    public String getDescription() {
        return description;
    }

    /**
     * 根据code 获取，枚举
     * @param code
     * @return
     */
    public static EsriGeometryType fromCode(String code) {
        for (EsriGeometryType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown geometry type: " + code);
    }
}
