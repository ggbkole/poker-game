package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

/**
 * 材料和表面处理
 * @author 13603
 */
@Data
public class ClBmcl {
    @ApiChat(value = "表面处理",type = "string",description = "[重要]提取图纸中【FINISH】明确标注的对应文字即可")
    private String finish;

    @ApiChat(value = "材料",type = "string",description = "提取图纸中【MAT'L:】明确标注的材料名称")
    private String mat;
}
