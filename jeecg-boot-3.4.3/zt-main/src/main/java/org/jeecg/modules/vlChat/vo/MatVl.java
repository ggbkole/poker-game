package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

@Data
@ApiChat(type = "string",description = "提取图纸表格中代表一个工业零件材料的名称")
public class MatVl {

    @ApiChat(value = "材料",type = "string",description = "提取图纸中【材料】或者【MAT'L:】明确标注的材料名称")
    private String mat;
}
