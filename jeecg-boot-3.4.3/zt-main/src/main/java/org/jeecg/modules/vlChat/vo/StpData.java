package org.jeecg.modules.vlChat.vo;

import lombok.Data;

import java.util.List;

/**
 * @author 13603
 */
@Data
public class StpData {
    /**
     * 实际体积（cm3）
     */
    private Double sjTj;
    /**
     * 实际表面积（cm2）
     */
    private Double sjBmj;

    /**
     * 加工时长（秒）
     */
    private Integer time;

    /**
     * 夹层
     */
    private List<JcVo>  jc;

    /**
     * 毛坯尺寸(mm)
     */
    private List<Double> mpcc;

    /**
     * 图片地址
     */
    private String img;

    /**
     * stl文件路径
     */
    private String stl;
}
