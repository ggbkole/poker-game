package org.jeecg.modules.message.websocket.vo;

import lombok.Data;

import javax.websocket.Session;

/**
 * 连接的webSocket vo
 * @author 13603
 */
@Data
public class LinkSocketVo {
    /**
     * 回话id
     */
    private String id;
    /**
     * 连接的平台类型
     */
    private String linkType;
    /**
     * 连接的用户id
     */
    private String userId;

    /**
     * 会话
     */
    private Session session;

    /**
     * 最后一次心跳时间
     */
    private Long lastHeartbeatTime;



    public LinkSocketVo(String linkType, String userId, Session session) {
        this.linkType = linkType;
        this.userId = userId;
        this.session = session;
        this.id = this.session.getId();
        this.lastHeartbeatTime = System.currentTimeMillis();
    }
}
