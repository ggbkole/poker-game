package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;


@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸一部分，请严格提取【粗糙度】：图形呈现为一个顶角约为 60 度的等边三角形，三角形的一条边水平，在三角形的上方有一条从左下往右上倾斜的短直线，用于表示工件表面的粗糙度要求相关的符号，请提取该符号下的值")
public class BmccdVo {


    @ApiChat(value = "表面粗糙度",type = "string",description = "[重要]提取图纸中：【其余】对应隔壁的数字，对应的 Ra 值（如 Ra 3.2），[注意]识别是否有小数点,没识别到则输出无")
    private String bmccd;
}
