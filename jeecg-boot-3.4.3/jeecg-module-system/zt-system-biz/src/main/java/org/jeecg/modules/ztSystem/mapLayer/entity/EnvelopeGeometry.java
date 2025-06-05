package org.jeecg.modules.ztSystem.mapLayer.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;

/**
 * 矩形
 * @author 13603
 */
@Data
public class EnvelopeGeometry extends MapGeometry{

    /**
     * 矩形左下角经度
     */
    private Double xmin;

    /**
     * 矩形左下角维度
     */
    private Double ymin;

    /**
     * 矩形右上角经度
     */
    private Double xmax;

    /**
     * 矩形右上角纬度
     */
    private Double ymax;


    @Override
    public MapGeometry setAttribute(String json) {
        if (StringUtils.isBlank(json)){
            throw new JeecgBootException("矩形类型数据格式错误！");
        }
        String[] split = json.split(",");
        if (split.length!=4){
            throw new JeecgBootException("矩形类型数据格式错误！");
        }
        this.setXmin(Double.parseDouble(split[0]));
        this.setYmin(Double.parseDouble(split[1]));
        this.setXmax(Double.parseDouble(split[2]));
        this.setYmax(Double.parseDouble(split[3]));
        return this;
    }
}
