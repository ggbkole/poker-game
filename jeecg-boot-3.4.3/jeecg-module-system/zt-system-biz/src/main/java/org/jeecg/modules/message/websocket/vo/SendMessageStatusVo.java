package org.jeecg.modules.message.websocket.vo;

import lombok.Data;

import java.util.List;

/**
 * 发送消息 后是否已经发送到对应的连接用户
 * @author 13603
 */
@Data
public class SendMessageStatusVo {

    /**
     * 发送的平台
     */
    private String linkType;

    /**
     * 发送给谁
     */
    private String toUserId;

    /**
     * 是否在连接状态发送成功
     */
    private Boolean success;
}
