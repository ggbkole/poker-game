package org.jeecg.modules.GisSystem.entity;

import com.google.gson.Gson;
import lombok.Data;
import org.jeecg.modules.GisSystem.enums.EsriGeometryType;
import org.jeecg.modules.GisSystem.enums.EsriSRUnit;
import org.jeecg.modules.GisSystem.enums.EsriSpatialRelType;
import org.jeecg.modules.GisSystem.enums.SpatialReference;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;

/**
 * 查询相关实体类
 * 查询实例
 * GisQuery query = new GisQuery();
 * // 设置属性查询条件
 * query.setWhere("status = 1");
 * // 设置空间查询条件
 * query.setGeometry(polygon);
 * query.setGeometryType(EsriGeometryType.POLYGON);
 * query.setSpatialRel(EsriSpatialRelType.INTERSECTS);
 * // 设置返回字段
 * query.setOutFields("id,name,type,geometry");
 * // 设置排序
 * query.setOrderByFields("createTime DESC");
 * // 设置分页
 * query.setResultOffset("0");
 * query.setResultRecordCount("10");
 * @author 13603
 */
@Data
public class GisQuery {
    /**
     * 查询条件
     */
    private String where="1=1";

    /**
     * 文本搜索条件，用于属性字段的模糊查询
     */
    private String text;
    /**
     * 查询的主键ids 通过逗号拼接构成
     */
    private String objectIds;

    /**
     * 时间查询条件，用于时间范围过滤
     */
    private String time;
    /**
     * 空间查询 实体
     */
    private MapGeometry geometry;
    /**
     * esriGeometryPolygon  多种类型 需加字典枚举
     */
    private EsriGeometryType geometryType;

    /**
     *  输入的坐标系 需添加字典枚举  4326
     */
    private SpatialReference inSR;

    /**
     * 空间查询条件 相交esriSpatialRelIntersects  等  需加字典枚举
     */
    private EsriSpatialRelType spatialRel;

    /**
     * 距离参数，用于缓冲区分析等空间操作
     */
    private String distance;

    /**
     * 空间单位，默认为英尺(esriSRUnit_Foot)
     * 可选值：esriSRUnit_Meter(米)、esriSRUnit_Kilometer(公里)等
     */
    private EsriSRUnit units;

    /**
     * 空间关系参数，用于自定义空间关系的详细设置
     */
    private String relationParam;

    /**
     * 输出的字段
     */
    private String outFields ="*";

    /**
     * 是否返回 Geometry
     */
    private Boolean returnGeometry=true;
    /**
     * 是否返回 TrueCurves
     */
    private Boolean returnTrueCurves = false;

    /**
     * 最大允许偏移量，用于简化几何图形
     */
    private String maxAllowableOffset;

    /**
     * 几何精度，控制返回几何图形的坐标精度
     */
    private String geometryPrecision;

    /**
     * 查询输出的坐标系 4326
     */
    private SpatialReference outSR;

    /**
     * HAVING子句，用于分组查询后的过滤条件
     */
    private String havingClause;

    private Boolean returnIdsOnly=false;

    private Boolean returnCountOnly=false;

    /**
     * 排序字段
     */
    private String orderByFields;
    /**
     * 分组统计字段，指定进行分组统计的字段列表
     */
    private String groupByFieldsForStatistics;

    /**
     * 统计参数，定义统计计算的方式和字段
     */
    private String outStatistics;

    /**
     * 是否返回Z值（高程值）
     */
    private Boolean returnZ = false;

    /**
     * 是否返回M值（测量值）
     */
    private Boolean returnM = false;

    /**
     * 地理数据库版本号，用于版本管理
     */
    private String gdbVersion;

    /**
     * 历史时刻，用于时态数据查询
     */
    private String historicMoment;

    private Boolean returnDistinctValues=false;

    /**
     * 查询结果的起始位置，用于分页
     */
    private String resultOffset;

    /**
     * 查询结果的记录数量，用于分页
     */
    private String resultRecordCount;

    private Boolean returnExtentOnly=false;

    /**
     * 基准面转换参数，用于不同坐标系统间的转换
     */
    private String datumTransformation;

    /**
     * 自定义参数值，用于特定查询场景
     */
    private String parameterValues;

    /**
     * 范围值参数，用于数值范围查询
     */
    private String rangeValues;

    /**
     * 量化参数，用于数据压缩和简化
     */
    private String quantizationParameters;

    /**
     * 要素编码方式，默认为esriDefault
     * 控制返回数据的编码格式
     */
    private String featureEncoding = "esriDefault";

    private String f="geojson";


    /**
     * 空间查询 实体
     * @return
     */
    public String getGeometry() {
        Gson gson = new Gson();
        return gson.toJson(this.geometry);
    }
    public void setGeometry(MapGeometry geometry) {
        this.geometry = geometry;
    }


    /**
     * EsriGeometryType
     */
    public String getGeometryType() {
        if (geometryType!=null){
            return geometryType.getCode();
        }
        return null;
    }
    public void setGeometryType(EsriGeometryType geometryType) {
        this.geometryType = geometryType;
    }
    public void setGeometryType(String geometryType) {
        this.geometryType = EsriGeometryType.fromCode(geometryType);
    }

    /**
     * EsriSpatialRelType
     */
    public String getSpatialRel() {
        if (spatialRel!=null){
            return spatialRel.getCode();
        }
        return null;
    }
    public void setSpatialRel(EsriSpatialRelType spatialRel) {
        this.spatialRel = spatialRel;
    }
    public void setSpatialRel(String spatialRel) {
        this.spatialRel = EsriSpatialRelType.fromCode(spatialRel);
    }

    /**
     * SpatialReference
     */
    public Integer getInSR() {
        if (inSR!=null){
            return inSR.getCode();
        }
        return null;
    }

    public void setInSR(Integer inSR) {
        this.inSR = SpatialReference.fromCode(inSR);
    }
    public void setInSR(SpatialReference inSR) {
        this.inSR = inSR;
    }

    public Integer getOutSR() {
        if (outSR!=null){
            return outSR.getCode();
        }
        return null;
    }

    public void setOutSR(Integer outSR) {
        this.outSR = SpatialReference.fromCode(outSR);
    }
    public void setOutSR(SpatialReference outSR) {
        this.outSR = outSR;
    }



    /**
     * EsriSRUnit
     */
    public String getUnits() {
        if (units!=null){
            return units.getCode();
        }
        return null;
    }

    public void setUnits(EsriSRUnit units) {
        this.units = units;
    }
    public void setUnits(String units) {
        this.units = EsriSRUnit.fromCode(units);
    }


    public GisQuery() {
        this.setUnits(EsriSRUnit.KILOMETER);
        this.setInSR(SpatialReference.WGS84);
        this.setOutSR(SpatialReference.WGS84);
    }
}
