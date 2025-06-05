package org.jeecg.modules.ztSystem.mapLayer.entity;

import lombok.Data;

/**
 * @author 13603
 */
@Data
public abstract class MapGeometry {

    @Data
    public static class SpatialReference{
        private Integer wkid;
        private Integer latestWkid;
    }

    public MapGeometry() {
        SpatialReference spatialReference = new SpatialReference();
        spatialReference.setWkid(4326);
        spatialReference.setLatestWkid(4326);
        this.spatialReference = spatialReference;
    }

    /**
     * 设置属性
     * @param json
     */
    public abstract MapGeometry setAttribute(String json);

    /**
     * 坐标系 对象
     */
    public SpatialReference spatialReference;

}
