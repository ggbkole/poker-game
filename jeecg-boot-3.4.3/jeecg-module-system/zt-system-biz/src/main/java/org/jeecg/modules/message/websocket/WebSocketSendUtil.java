package org.jeecg.modules.message.websocket;
import com.google.gson.Gson;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.message.websocket.vo.LinkSocketVo;
import org.jeecg.modules.message.websocket.vo.MessageVo;
import org.jeecg.modules.message.websocket.vo.MsgData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 发送 WebSockert 工具类
 * @author 13603
 */
@Component
public class WebSocketSendUtil {

    @Autowired
    private ZtWebSocket ztWebSocket;

    @Autowired
    private Gson gson;

    /**
     * 转发消息 并将转发的消息的情况 告诉发送人
     * @param message 消息内容
     * @param businessType 业务标识,默认为系统
     * @param linkType 发送给哪个平台(SocketLinkTypeEnum), 默认所有平台
     * @param sendUserIds 发送给哪些用户，为空默认所有用户
     * @param expiresTime 超时时间，等下次建立连接 重新发送该消息，默认0
     */
    public List<String> relayMessageSend(String message, String businessType, SocketLinkTypeEnum linkType, List<String> sendUserIds, Long expiresTime) {
        //业务消息
        MsgData msgData = new MsgData();
        msgData.setCmd(businessType);
        msgData.setMsgTxt(message);
        String msgDataStr = gson.toJson(msgData);
        //消息实体
        MessageVo messageVo = new MessageVo();
        messageVo.setMessage(msgDataStr);
        messageVo.setLinkType(linkType.getValue());
        messageVo.setToUserIds(sendUserIds);
        messageVo.setExpiresTime(expiresTime);

       return ztWebSocket.relayMessage(messageVo);
    }

    /**
     * 发送消息
     * @param messageVo
     * @return
     */
    public List<String> relayMessageSend(MessageVo messageVo) {
        SocketLinkTypeEnum linkTypeEnum = SocketLinkTypeEnum.getEnumByValue(messageVo.getLinkType());
        if (linkTypeEnum == null){
            throw new JeecgBootException("错误请选择对应发送的对应的客户端");
        }
        return ztWebSocket.relayMessage(messageVo);
    }


    /**
     * 所有平台的所有用户发送消息，业务类型默认为系统
     * @param message 消息内容
     */
    public List<String> relayMessageSend(String message) {
       return this.relayMessageSend(message,"sys", SocketLinkTypeEnum.ALL, new ArrayList<>(),1L);
    }

    /**
     * 指定业务的所有平台用户发送消息
     * @param message 消息内容
     * @param businessType 业务类型
     */
    public List<String> relayMessageSend(String message,String businessType) {
        return this.relayMessageSend(message, businessType, SocketLinkTypeEnum.ALL, new ArrayList<>(),1L);
    }
    /**
     * 指定业务指定平台的所有平台用户发送消息
     * @param message 消息内容
     * @param businessType 业务类型
     */
    public List<String> relayMessageSend(String message,String businessType,SocketLinkTypeEnum socketLinkTypeEnum) {
        return this.relayMessageSend(message,businessType, socketLinkTypeEnum, new ArrayList<>(),1L);
    }

    /**
     * 指定平台、指定业务、指定用户发送消息
     * @param message
     * @param linkType
     * @param sendUserIds
     */
    public List<String> relayMessageSend(String message, String businessType, SocketLinkTypeEnum linkType, List<String> sendUserIds) {
        return this.relayMessageSend(message, businessType, linkType, sendUserIds,1L);
    }


    /**
     * 定时任务，每 1 分钟检查一次是否有超过 2 分钟没有心跳的连接
     */
    @Scheduled(fixedRate = 60000)
    public void checkHeartbeat() {
        ZtWebSocket.checkHeartbeat();
    }


}
