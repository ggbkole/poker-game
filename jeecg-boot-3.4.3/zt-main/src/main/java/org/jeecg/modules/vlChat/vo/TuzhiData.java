package org.jeecg.modules.vlChat.vo;

import lombok.Data;

/**
 * @author 13603
 */
@Data
public class TuzhiData {
    /**
     * 二维图纸识别的数据
     */
    private TuZhi tuZhi;

    /**
     * 三维模型识别的数据
     */
    private StpData stpData;
}
