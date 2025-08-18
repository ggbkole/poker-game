package org.jeecg.modules.message.websocket;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import io.minio.messages.Identity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.WebsocketConst;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.message.websocket.vo.LinkSocketVo;
import org.jeecg.modules.message.websocket.vo.MessageVo;
import org.jeecg.modules.message.websocket.vo.SendMessageStatusVo;
import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * WebsocketFilter
 * @author 13603
 */
@Component
//@Slf4j
@ServerEndpoint("/websocket/{linkType}/{userId}")
public class ZtWebSocket {

    /**线程安全Map*/
    private static final ConcurrentHashMap<String, LinkSocketVo> SESSION_POOL = new ConcurrentHashMap<>();

    private static Gson gson = new Gson();

    private static RedisTemplate<String,Object> redisTemplate;

    @Autowired
    public void setRedisTemplate(RedisTemplate<String,Object>  redis) {
        redisTemplate = redis;
    }


    /**
     * 连接
     * @param session
     * @param userId
     */
    @OnOpen
    public void onOpen(Session session,@PathParam(value = "linkType") String linkType ,@PathParam(value = "userId") String userId) {
        try {
            LinkSocketVo linkSocket = new LinkSocketVo(linkType,userId,session);
            SESSION_POOL.put(linkSocket.getId(), linkSocket);
          //  log.info("【系统 ZtWebSocket】{}:有新的连接，总链接数为{}:",linkType,SESSION_POOL.size());
            this.initSend(linkType,userId);
        } catch (Exception e) {
        }
    }

    /**
     * 链接前 是否有人发送过 消息给他有的话需要再次发送
     * @param linkType
     * @param userId
     */
    private void initSend(String linkType,String userId){
        // 查看是否有之前别的用户发送 给直接的消息 连接后获取这些消息 再次发送
        Set<String> keys = redisTemplate.keys(ZtCacheConstant.WEB_SOCKET_CACHE+ "*");
        if (keys==null && keys.size()==0){
            return;
        }
        for (String key : keys) {
            MessageVo messageVo = (MessageVo)redisTemplate.opsForValue().get(key);
            assert messageVo != null;
            if (!messageVo.getLinkType().equals(linkType)){
                continue;
            }
            List<String> toUserIds = Optional.of(messageVo.getToUserIds()).orElse(new ArrayList<>());
            for (String toUserId : toUserIds) {
                SocketLinkTypeEnum enumByValue = SocketLinkTypeEnum.getEnumByValue(messageVo.getLinkType());
                if (!userId.equals(toUserId) || enumByValue==null){
                    continue;
                }
                this.pushMessage(enumByValue,userId,messageVo.getMessage());
                // TODO 更新对应的发送状态  messageVo.getId() 和  userId 当前连接人id 查询数据更新成 延时接收的状态
            }
            // 发送过的消息需要删除
            toUserIds.removeIf(item -> item.equals(userId));
            if (toUserIds.size()==0){
                redisTemplate.delete(key);
            }else {
                Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
                messageVo.setToUserIds(toUserIds);
                if (expire != null && expire > 0) {
                    redisTemplate.opsForValue().set(key,messageVo, expire, TimeUnit.SECONDS);
                }
            }
        }
    }

    /**
     * 连接关闭
     * @param userId
     */
    @OnClose
    public void onClose(Session session,@PathParam("userId") String userId) {
        try {
            LinkSocketVo linkSocket= SESSION_POOL.get(session.getId());
            if (linkSocket!=null){
                SESSION_POOL.remove(session.getId());
               // log.info("【系统 ZtWebSocket】{}连接断开，总数为{}:", linkSocket.getLinkType() ,SESSION_POOL.size());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 配置错误信息处理
     *
     * @param session
     * @param t
     */
    @OnError
    public void onError(Session session, Throwable t) {
       // log.warn("【系统 ZtWebSocket】消息出现错误{}",t.getStackTrace());
    }

    /**
     {
     "message": "111",
     "linkType":"app",
     "toUserIds":["2","3"],
     "expiresTime":10
     }
     * ws接受客户端消息
     */
    @OnMessage
    public void onMessage(String message, Session session,@PathParam(value = "userId") String userId) {
        // 心跳响应
        if(!"ping".equals(message) && !WebsocketConst.CMD_CHECK.equals(message)){
            //log.info("【系统 ZtWebSocket】收到客户端消息:" + message);
        }
        //如果不是 JSON 格式就直接发送 这个是发送给自己
        if (!isJSONValid(message)){
            //心跳响应
            this.heartbeat(session);
            return;
        }
        // 如果是Json格式
        this.relayMessageSend(message,userId);
    }

    /**
     * 心跳响应
     * @param session 会话
     */
    private void heartbeat(Session session) {
        JSONObject obj = new JSONObject();
        //业务类型
        obj.put(WebsocketConst.MSG_CMD, WebsocketConst.CMD_CHECK);
        //消息内容
        obj.put(WebsocketConst.MSG_TXT, "心跳响应");
        LinkSocketVo linkSocket = SESSION_POOL.get(session.getId());
        if (linkSocket==null){
            throw new JeecgBootException("心跳：错误！");
        }
        //log.info("【系统 heartbeat】:心跳响应");
        linkSocket.setLastHeartbeatTime( System.currentTimeMillis());
        try {
            linkSocket.getSession().getBasicRemote().sendText(obj.toJSONString());
        } catch (IOException e) {
         //   log.error(e.getMessage(),e);
        }
    }

    /**
     * 转发的消息
     * @param messageVo
     */
    public List<String> relayMessage(MessageVo messageVo){
        // 生成一个消息id
        messageVo.setId(IdWorker.getIdStr());
        // 发送的消息内容
        String toMessage = messageVo.getMessage();
        // 发送给的用户
        List<String> toUserIds = Optional.of(messageVo.getToUserIds()).orElse(new ArrayList<>());
        SocketLinkTypeEnum linkTypeEnum = SocketLinkTypeEnum.getEnumByValue(messageVo.getLinkType());
        // 发送的对应用户是否发送成功
        List<SendMessageStatusVo> statusVos = this.pushMessages(linkTypeEnum, toUserIds, toMessage);
        // 发送成功的用户
        List<String> successUserIds = statusVos.stream().filter(SendMessageStatusVo::getSuccess).map(SendMessageStatusVo::getToUserId).collect(Collectors.toList());
        // 没有发送成功的用户
        List<String> remainingUserIds = toUserIds.stream().filter(id -> !successUserIds.contains(id)).collect(Collectors.toList());

        //过期时间，redis不能村0，否则会报错
        Long expiresTime = messageVo.getExpiresTime() ==null || messageVo.getExpiresTime() ==0 ? 1 :messageVo.getExpiresTime();
        messageVo.setToUserIds(remainingUserIds);
        // 没有发送成功的用户需 加入redis 并设置过期时间 expiresTime 等下次建立连接 重新发送该消息
        redisTemplate.opsForValue().set(ZtCacheConstant.WEB_SOCKET_CACHE+":"+System.currentTimeMillis(),messageVo, expiresTime, TimeUnit.SECONDS);

        // TODO 记录发送的消息列表

        // 不成功的用户
        return  remainingUserIds;
    }

    /**
     * 转发消息 并将转发的消息的情况 告诉发送人
     * @param messageJson
     * @param userId
     */
    private void relayMessageSend(String messageJson,String userId){
        // 如果是JSON 格式
        MessageVo messageVo = gson.fromJson(messageJson, MessageVo.class);
        messageVo.setToUserIds(Optional.of(messageVo.getToUserIds()).orElse(new ArrayList<>()));
        String linkType = messageVo.getLinkType();
        // 如果不存在该类型 就直接发送消息给自己
        if (!SocketLinkTypeEnum.checkValueExist(linkType)){
            this.pushMessage(userId,Result.error("发送平台类型不存在").toString());
            return;
        }
        // 转发消息给对应的用户,remainingUserIds 没有及时接收的用户id
        List<String> remainingUserIds = this.relayMessage(messageVo);
        Result<?> result = Result.error("存在未建立链接的用户",remainingUserIds);
        if (remainingUserIds.size()==0){
            result = Result.OK();
        }
        this.pushMessage(userId,result.toString());
    }




    /**
     * ws推送消息 推送给对应用户 所有平台连接的消息
     * @param userId  用户id
     * @param message 消息
     */
    public void pushMessage(String userId, String message) {
        this.pushMessage(SocketLinkTypeEnum.ALL,userId,message);
    }

    /**
     * 给所有平台连接着的用户群发消息
     * @param message 消息
     */
    public void pushMessage(String message) {
        this.pushMessage(SocketLinkTypeEnum.ALL,"",message);
    }


    /**
     * ws推送消息 推送给对应用户 对应平台的会话消息
     * @param linkTypeEnum  传递 SocketLinkTypeEnum 发送到什么平台
     * @param userId     发送给谁
     * @param message 消息
     */
    public SendMessageStatusVo pushMessage(SocketLinkTypeEnum linkTypeEnum, String userId, String message) {
      //  log.info("【系统 ZtWebSocket】推送消息给【{}】用户{}:{}",linkTypeEnum.getText(),userId,message);
        SendMessageStatusVo  messageStatus = new SendMessageStatusVo();
        messageStatus.setToUserId(userId);
        messageStatus.setSuccess(false);
        messageStatus.setLinkType(linkTypeEnum.getValue());

        for (Map.Entry<String, LinkSocketVo> item : SESSION_POOL.entrySet()) {
            LinkSocketVo socketVo = item.getValue();
            // 给对应用户发送消息
            try {
                if (!socketVo.getUserId().equals(userId) && StringUtils.isNotBlank(userId)){
                    continue;
                }
                String linkType = socketVo.getLinkType();
                if (linkTypeEnum != SocketLinkTypeEnum.ALL &&  !linkTypeEnum.getValue().equals(linkType)){
                    continue;
                }
                Session session = socketVo.getSession();
                synchronized (session){
                    //log.info("【系统 ZtWebSocket】推送单人消息:" + message);
                    session.getBasicRemote().sendText(message);
                    messageStatus.setLinkType(socketVo.getLinkType());
                    messageStatus.setSuccess(true);
                }
            } catch (Exception e) {
                //log.error(e.getMessage(),e);
            }
        }
        return messageStatus;
    }

    /**
     * ws推送消息 推送给对应多个用户 对应平台的会话消息
     * @param linkTypeEnum 传递 SocketLinkTypeEnum 发送到什么平台
     * @param userIds  发送给哪些人
     * @param message 消息
     */
    public List<SendMessageStatusVo> pushMessages(SocketLinkTypeEnum linkTypeEnum, List<String> userIds, String message){
        List<SendMessageStatusVo> statusVoList = new ArrayList<>();
        if (userIds==null || userIds.size()==0){
            //  如果是空 就发送给连接的所有人
            userIds = SESSION_POOL.entrySet().stream().map(item -> item.getValue().getUserId()).collect(Collectors.toList());
        }
        userIds = userIds.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        for (String userId : userIds) {
            SendMessageStatusVo messageStatusVo = this.pushMessage(linkTypeEnum, userId, message);
            statusVoList.add(messageStatusVo);
        }
        return statusVoList;
    }


    /**
     * 检查是否json 格式
     * @param test 字符串值
     * @return
     */
    private boolean isJSONValid(String test) {
        try {
            new ObjectMapper().readTree(test);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 定时任务，每 1 分钟检查一次是否有超过 3 分钟没有心跳的连接
     */
    public static void checkHeartbeat() {
        long now = System.currentTimeMillis();
        long fiveMinutes = 3 * 60 * 1000;
        for (Map.Entry<String, LinkSocketVo> entry : SESSION_POOL.entrySet()) {
            LinkSocketVo linkSocket = entry.getValue();
            if (now - linkSocket.getLastHeartbeatTime() > fiveMinutes) {
                SESSION_POOL.remove(entry.getKey());
                //log.info("【系统 ZtWebSocket】{}连接因 3 分钟无心跳被清除，总数为{}:", linkSocket.getLinkType() ,SESSION_POOL.size());
            }
        }
    }

}
