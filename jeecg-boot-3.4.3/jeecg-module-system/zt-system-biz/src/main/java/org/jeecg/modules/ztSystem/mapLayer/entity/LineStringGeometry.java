package org.jeecg.modules.ztSystem.mapLayer.entity;

import com.google.gson.Gson;
import lombok.Data;

/**
 * 线类型 Geometry
 * @author 13603
 */
@Data
public class LineStringGeometry extends MapGeometry{

    /**
     * 由最小单位[1,2] 组成的二位数组的json 字符串
     * [ [ [1,2],[2,3] ] ]
     */
    private Object paths;

    public LineStringGeometry() {
        super();
    }

    @Override
    public LineStringGeometry setAttribute(String json) {
        this.paths = new Gson().fromJson(json, Object.class);
        return this;
    }
}
