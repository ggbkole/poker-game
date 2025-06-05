package org.jeecg.modules.GisSystem.enums;

/**
 * https://www.zhihu.com/tardis/bd/art/680293967?source_id=1001
 * WKID	对应的
 * 地理坐标系：https://developers.arcgis.com/javascript/3/jshelp/gcs.htm
 * 投影坐标系：https://developers.arcgis.com/javascript/3/jshelp/pcs.htm
 * @author 13603
 */
public enum SpatialReference {

    // 常用地理坐标系
    WGS84(4326, "WGS 1984", "GPS全球定位系统使用的标准坐标系"),
    WEB_MERCATOR(3857, "Web Mercator", "Web墨卡托投影，用于网络地图"),

    // 中国坐标系
    CGCS2000(4490, "CGCS2000", "中国国家大地坐标系2000"),
    CGCS2000_3_Degree_GK_Zone_38(4526, "CGCS2000_3_Degree_GK_Zone_38", "中国国家大地坐标系2000,38度带"),
    BEIJING54(4214, "Beijing 1954", "北京54坐标系"),
    XIAN80(4610, "Xian 1980", "西安80坐标系"),

    // 投影坐标系
    UTM_ZONE50N(32650, "UTM Zone 50N", "UTM投影带50N"),
    GAUSS_KRUGER_3(4513, "Gauss-Kruger 3", "高斯克吕格3度带"),

    // 其他常用
    NAD83(4269, "NAD83", "北美1983"),
    ETRS89(4258, "ETRS89", "欧洲1989");

    private final Integer code;
    private final String name;
    private final String description;

    SpatialReference(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static SpatialReference fromCode(Integer code) {
        for (SpatialReference sr : values()) {
            if (sr.getCode().equals(code)) {
                return sr;
            }
        }
        throw new IllegalArgumentException("未知的空间参考: " + code);
    }
}
