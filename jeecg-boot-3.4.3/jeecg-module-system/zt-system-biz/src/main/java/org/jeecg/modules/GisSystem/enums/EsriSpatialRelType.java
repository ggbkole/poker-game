package org.jeecg.modules.GisSystem.enums;

/**
 * 空间关系类型的枚举
 * @author 13603
 */
public enum EsriSpatialRelType {

    /**
     * 相交
     */
    INTERSECTS("esriSpatialRelIntersects", "相交"),
    /**
     *包含
     */
    CONTAINS("esriSpatialRelContains", "包含"),
    /**
     *穿过
     */
    CROSSES("esriSpatialRelCrosses", "穿过"),
    /**
     *边界框相交
     */
    ENVELOPE_INTERSECTS("esriSpatialRelEnvelopeIntersects", "边界框相交"),
    /**
     *索引相交
     */
    INDEX_INTERSECTS("esriSpatialRelIndexIntersects", "索引相交"),
    /**
     *重叠
     */
    OVERLAPS("esriSpatialRelOverlaps", "重叠"),
    /**
     *接触
     */
    TOUCHES("esriSpatialRelTouches", "接触"),
    /**
     *位于内部
     */
    WITHIN("esriSpatialRelWithin", "位于内部"),
    /**
     *自定义关系
     */
    RELATION("esriSpatialRelRelation", "自定义关系"),
    /**
     *不相交
     */
    DISJOINT("esriSpatialRelDisjoint", "不相交");

    private final String code;
    private final String description;

    EsriSpatialRelType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code 获取，枚举
     * @param code
     * @return
     */
    public static EsriSpatialRelType fromCode(String code) {
        for (EsriSpatialRelType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown spatial relation type: " + code);
    }
}
