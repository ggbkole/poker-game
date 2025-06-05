package org.jeecg.modules.ztSystem.mapLayer.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;

/**
 * 点类型 的Geometry
 * @author 13603
 */
@Data
public class PointGeometry extends MapGeometry{
    private double x;
    private double y;

    public PointGeometry() {
        super();
    }

    @Override
    public PointGeometry setAttribute(String json) {
        if (StringUtils.isBlank(json)){
            throw new JeecgBootException("点类型数据格式错误！");
        }
        String[] split = json.split(",");
       if (split.length!=2){
           throw new JeecgBootException("点类型数据格式错误！");
       }
        this.setX(Double.parseDouble(split[0]));
        this.setY(Double.parseDouble(split[1]));

        return this;
    }
}
