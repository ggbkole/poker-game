package org.jeecg.modules.vlChat.vo;

import lombok.Data;

/**
 * @author 13603
 */
@Data
public class TuzhiData {

    private String fileName;

    /**
     * 二维图纸识别的数据
     */
    private TuZhi tuZhi;

    /**
     * 三维模型识别的数据
     */
    private StpData stpData;

    /**
     * 2d 图纸文件路径
     */
    private String file2DPath;

    /**
     * 2d 图纸文件路径
     */
    private String fileImgPath;


    /**
     * 3d 图纸文件路径
     */
    private String file3DPath;


}
