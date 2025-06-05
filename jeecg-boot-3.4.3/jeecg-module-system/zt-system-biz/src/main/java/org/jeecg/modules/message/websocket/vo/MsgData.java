package org.jeecg.modules.message.websocket.vo;

import lombok.Data;

/**
 * 消息实体类
 */
@Data
public class MsgData {
    private String cmd;
    private String msgTxt;
}
