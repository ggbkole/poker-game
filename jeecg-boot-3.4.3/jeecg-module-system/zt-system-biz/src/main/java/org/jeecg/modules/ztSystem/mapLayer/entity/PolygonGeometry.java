package org.jeecg.modules.ztSystem.mapLayer.entity;

import com.google.gson.Gson;
import lombok.Data;

import java.util.List;

/**
 * 面类型 Geometry
 * @author 13603
 */
@Data
public class PolygonGeometry extends MapGeometry{

    public PolygonGeometry() {
        super();
    }

    /**
     * 由最小单位[1,2] 组成的二位数组的json 字符串
     * [ [ [1,2],[2,3] ] ]
     */
    private Object rings;

    @Override
    public PolygonGeometry setAttribute(String json) {
        this.rings = new Gson().fromJson(json, Object.class);
        return this;
    }
}
