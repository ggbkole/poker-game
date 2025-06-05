package org.jeecg.modules.ztSystem.mapLayer.entity;

import lombok.Data;

import java.util.Map;

/**
 * @author 13603
 */
@Data
public class MapFeature<T extends MapGeometry> {
    private T geometry;
    private Map<String,Object> attributes;

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes( Map<String,Object> targetMap) {
        // 获取实体类 属性 并转化为HashMap
        this.attributes = targetMap;
    }
}
