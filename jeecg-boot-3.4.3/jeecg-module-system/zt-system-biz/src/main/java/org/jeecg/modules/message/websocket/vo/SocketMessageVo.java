package org.jeecg.modules.message.websocket.vo;

import lombok.Data;

import java.util.List;

/**
 * 消息传输类型对象
 * @author 13603
 */
@Data
public class SocketMessageVo {
    /**
     * 消息内容
     */
    private String message;
    /**
     * 发送的平台
     */
    private String linkType;
    /**
     * 发送人的用户id
     */
    private String userId;
    /**
     * 发送给谁
     */
    private String toUserId;
    /**
     * 房间号
     */
    private String roomId;
    /**
     * 创建的聊天室的时间
     */
    private String createTime;
    /**
     * 状态
     */
    private String status;
    private String error;
}
