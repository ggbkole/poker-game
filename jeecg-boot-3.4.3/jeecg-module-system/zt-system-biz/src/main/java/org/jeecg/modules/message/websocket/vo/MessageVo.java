package org.jeecg.modules.message.websocket.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 消息类型
 * @author 13603
 */
@Data
public class MessageVo {

    /**
     * 消息id 唯一标识
     */
    @ApiModelProperty(value = "消息id 唯一标识")
    private String id;

    /**
     * 消息的内容
     */
    @ApiModelProperty(value = "消息的内容")
    private String message;

    /**
     * 发送的平台
     */
    @ApiModelProperty(value = "发送的平台 ht app map all")
    private String linkType;

    /**
     * 发送给哪些人
     */
    @ApiModelProperty(value = "接受人，为空的话就是全体websocket在线用户")
    private List<String> toUserIds;

    /**
     * 到期时间（xx秒后过期）
     */
    @ApiModelProperty(value = "到期时间（xx秒后过期），第一时间没连接上来，在xx秒未过期前，连接上来仍能接受到消息")
    private Long expiresTime;
}
