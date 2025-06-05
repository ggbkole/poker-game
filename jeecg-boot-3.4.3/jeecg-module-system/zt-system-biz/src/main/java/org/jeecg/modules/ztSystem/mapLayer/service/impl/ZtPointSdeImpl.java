package org.jeecg.modules.ztSystem.mapLayer.service.impl;

import org.jeecg.modules.ztSystem.mapLayer.entity.MapFeature;
import org.jeecg.modules.ztSystem.mapLayer.entity.PointGeometry;
import org.jeecg.modules.ztSystem.mapLayer.vo.MapResult;

import java.util.Map;


/**
 * Point点类型 上层服务类
 * @author 13603
 */
public class ZtPointSdeImpl extends ZtSdeImpl<PointGeometry> {

    public ZtPointSdeImpl(String url) {
        super(url,PointGeometry.class);
    }
    public ZtPointSdeImpl(String url,Class<?> beanClazz) {
        super(url,PointGeometry.class,beanClazz);
    }

    private MapFeature<PointGeometry> getMapFeature(Object obj, double x, double y){
        MapFeature<PointGeometry> feature = new MapFeature<>();
        Map<String, Object> attributesMap = this.getAttributesMap(obj);
        feature.setAttributes(attributesMap);
        PointGeometry point = new PointGeometry();
        point.setX(x);
        point.setY(y);
        feature.setGeometry(point);
        return feature;
    }

    /**
     * 添加一个点
     * @param obj
     * @param x
     * @param y
     * @return
     */
    public String addPoint(Object obj, double x, double y) {
        MapFeature<PointGeometry> feature = this.getMapFeature(obj,x,y);
        MapResult.Result result = this.getSdeUtil().addFeature(feature);
        if (result.getSuccess()){
            return result.getObjectId().toString();
        }
        return "";
    }


    public String updatePoint(Object obj, double x, double y) {
        MapFeature<PointGeometry> feature = this.getMapFeature(obj,x,y);
        MapResult.Result result = this.getSdeUtil().updateFeature(feature);
        if (result.getSuccess()){
            return result.getObjectId().toString();
        }
        return "";
    }

}
