package org.jeecg.modules.ztSystem.mapLayer.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;

/**
 * 圆类型格式数据
 * @author 13603
 */
@Data
public class CircleGeometry extends MapGeometry{

    @Data
    public static class Point {
        private Double x;  // 经度
        private Double y;  // 纬度
    }

    /**
     * 园心
     */
    private Point center;
    /**
     * 半径
     */
    private Double radius;

    @Override
    public MapGeometry setAttribute(String json) {
        if (StringUtils.isBlank(json)){
            throw new JeecgBootException("圆类型数据格式错误！");
        }
        String[] split = json.split(",");
        if (split.length!=3){
            throw new JeecgBootException("圆类型数据格式错误！");
        }
        Point center = new Point();
        center.setX(Double.parseDouble(split[0]));
        center.setY(Double.parseDouble(split[1]));
        this.setCenter(center);
        this.setRadius(Double.parseDouble(split[2]));
        return this;
    }
}
