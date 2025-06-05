package org.jeecg.modules.message.websocket.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.ZtAreaData.entity.ZtAreaData;
import org.jeecg.modules.message.websocket.WebSocketSendUtil;
import org.jeecg.modules.message.websocket.vo.MessageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author 13603
 */
@Api(tags="WebSocket 发送消息")
@RestController
@RequestMapping("/WebSocket/Msg")
public class WebSocketController {

    @Autowired
    private WebSocketSendUtil webSocketSendUtil;

    /**
     * 消息发送
     * @return
     */
    @ApiOperation(value="WebSocket-发送消息", notes="WebSocket-发送消息")
    @GetMapping(value = "/send")
    public Result<?> send(MessageVo messageVo) {
        // 不在线的用户
        List<String> notOnlineUserList= webSocketSendUtil.relayMessageSend(messageVo);
        return Result.OK(notOnlineUserList);
    }
}
