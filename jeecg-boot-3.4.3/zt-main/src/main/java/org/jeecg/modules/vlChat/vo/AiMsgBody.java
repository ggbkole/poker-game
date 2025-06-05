package org.jeecg.modules.vlChat.vo;

import lombok.Data;

/**
 * @author 13603
 */
@Data
public class AiMsgBody {

    private String model;

    private ChatVo.Message message;
}
