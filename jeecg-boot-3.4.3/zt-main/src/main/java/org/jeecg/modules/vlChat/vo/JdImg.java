package org.jeecg.modules.vlChat.vo;


import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸一部分，你的主要任务就提取图纸中的最小的精度,请确保准确无误")
public class JdImg {

    @ApiChat(value = "精度",type = "number",description = "【重要】提取图纸中提取出最小的精度,如果没有直接输出0即可")
    private Double jd;
}
