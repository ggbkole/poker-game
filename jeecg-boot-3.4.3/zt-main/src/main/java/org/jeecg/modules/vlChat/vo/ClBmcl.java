package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

/**
 * 材料和表面处理
 * @author 13603
 */
@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸一部分，请严格按照以下要求提取指定字段信息，确保内容准确无误：")
public class ClBmcl {
    @ApiChat(value = "表面处理",type = "string",description = "[重要]提取图纸【表面处理】、【表处】或者【FINISH】明确标注的文字即可")
    private String finish;

    @ApiChat(value = "材料",type = "string",description = "提取图纸中【材料】或者【MAT'L:】明确标注的材料名称")
    private String mat;

    @ApiChat(value = "零件名称",type = "string",description = "提取图纸中【零件】或者【TITLE:】对应的名称")
    private String title;

    @ApiChat(value = "热处理",type = "string",description = "识别图纸中关于热处理工艺")
    private String rcl;
}
