package org.jeecg.modules.vlChat.vo;


import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

@Data
@ApiChat(type = "string",description = "提取最接近顶部的文本文字")
public class IdCode {
    @ApiChat(value = "提取文字文本",type = "string",description = "精确识别图片中的中间连续的文字，其中通常包含【-】【(】【)】等文本")
    private String code;
}
