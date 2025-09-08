package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;


@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸一部分，请严格按照以下要求提取指定字段信息，确保内容准确无误：")
public class BmccdVo {


    @ApiChat(value = "表面粗糙度",type = "string",description = "[重要]提取图纸中：【其余】对应隔壁的数字，对应的 Ra 值（如 Ra 3.2），[注意]识别是否有小数点,没识别到则输出无")
    private String bmccd;
}
