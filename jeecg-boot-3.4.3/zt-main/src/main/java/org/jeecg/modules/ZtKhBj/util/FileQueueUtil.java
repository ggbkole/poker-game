package org.jeecg.modules.ZtKhBj.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.ZtKhBj.vo.MsgJson;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.message.websocket.WebSocketSendUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 文件识别队列
 */
@Component
@Slf4j
public class FileQueueUtil {
    @Autowired
    private WebSocketSendUtil webSocketSendUtil;

    @Autowired
    @Lazy
    private IZtLjbjService ztLjbjService;


    @Value("${zt.ug.max}")
    private Integer max;

    /**
     * 执行
     */
    Consumer<TaskData> taskProcessor = taskData ->{
        String userId = taskData.getUserId();
        String msgId = taskData.getMsgId();
        String type = "aiZipUpload";
        List<String> userIds = Collections.singletonList(userId);
        Long time = 30L;
        try {
            MsgJson websocket = new MsgJson();
            websocket.setSuccess(true);
            websocket.setMsg("开始识别");
            websocket.setState(TaskEnum.SBZ.getValue());
            taskData.setStatus(TaskEnum.SBZ.getValue());
            websocket.setMsgId(msgId);
            String jsonString = JSONObject.toJSONString(websocket);
            webSocketSendUtil.relayMessageSend(jsonString,type , SocketLinkTypeEnum.HT,userIds ,time);
            ztLjbjService.sbZipData(taskData);
            MsgJson websocket2 = new MsgJson();
            websocket2.setSuccess(true);
            taskData.setSuccess(true);
            websocket2.setMsg("识别成功");
            websocket2.setState(TaskEnum.SBWC.getValue());
            websocket2.setMsgId(msgId);
            String jsonString2 = JSONObject.toJSONString(websocket2);
            webSocketSendUtil.relayMessageSend(jsonString2, type, SocketLinkTypeEnum.HT, userIds,time);
        }catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            taskData.setSuccess(false);
            MsgJson websocket = new MsgJson();
            websocket.setSuccess(false);
            websocket.setMsg("识别错误");
            websocket.setState(TaskEnum.SBWC.getValue());
            websocket.setMsgId(msgId);
            String jsonString = JSONObject.toJSONString(websocket);
            webSocketSendUtil.relayMessageSend(jsonString, type, SocketLinkTypeEnum.HT, userIds,time);
        }
        taskData.setStatus(TaskEnum.SBWC.getValue());
    };

    private ProcessData<TaskData> taskDataProcessData;


    /**
     * 初始化执行
     */
//    @PostConstruct
//    public void init() {
//        taskDataProcessData = new ProcessData<>();
//        FileProcessPipeline<TaskData> tFileProcessPipeline = new FileProcessPipeline<>("main",max,taskProcessor);
//        // 线程结束时销毁
////        tFileProcessPipeline.setOnDestroy(()->{
////            //taskDataProcessData.setTaskData(new ArrayList<>());
////        });
//        List<TaskData>  list = new ArrayList<>();
//        taskDataProcessData.setProcessPipeline(tFileProcessPipeline);
//        taskDataProcessData.setTaskData(list);
//    }


    /**
     *  给指定管道插入一个任务
     * @param item
     */
    public void add(TaskData item){
        if (taskDataProcessData==null || taskDataProcessData.getProcessPipeline().isShutdown){
            taskDataProcessData = new ProcessData<>();
            FileProcessPipeline<TaskData> tFileProcessPipeline = new FileProcessPipeline<>("main",max,taskProcessor);
            List<TaskData>  list = new ArrayList<>();
            taskDataProcessData.setProcessPipeline(tFileProcessPipeline);
            taskDataProcessData.setTaskData(list);
        }

        FileProcessPipeline<TaskData> pipeLine = taskDataProcessData.getProcessPipeline();
        List<TaskData> taskData = taskDataProcessData.getTaskData();
        pipeLine.submitTask(item);
        taskData.add(item);
    }

    /**
     * 获取对应分组下的识别列表
     * @param lineId
     * @return
     */
    public List<TaskData> getTaskListLineId(String lineId) {
        Map<String, List<TaskData>> collect = this.getTaskDataMap();
        return Optional.ofNullable(collect.get(lineId)).orElse(new ArrayList<>());
    }

    /**
     * 获取识别的所有数据 并且根据父id 分组
     * @return
     */
    public Map<String, List<TaskData>> getTaskDataMap() {
        List<TaskData> taskData = new ArrayList<>();
        if (taskDataProcessData!=null){
            taskData = Optional.ofNullable(taskDataProcessData.getTaskData()).orElse(new ArrayList<>());
        }

        return taskData.stream().collect(Collectors.groupingBy(TaskData::getId));
    }

    /**
     * 停止一个分组的分析
     * @param id
     */
    public void stopLine(String id) {
        Map<String, List<TaskData>> taskDataMap = this.getTaskDataMap();
        List<TaskData> taskData = taskDataMap.get(id);
        if (taskData!=null){
            for (TaskData taskDatum : taskData) {
                taskDatum.setStop(true);
            }
        }
    }

    /**
     * 停止一条的分析
     * @param id
     * @param msgId
     */
    public void stop(String id, String msgId) {
        Map<String, List<TaskData>> taskDataMap = this.getTaskDataMap();
        List<TaskData> taskData = taskDataMap.get(id);
        if (taskData!=null){
            for (TaskData taskDatum : taskData) {
                if (taskDatum.getMsgId().equals(msgId)){
                    taskDatum.setStop(true);
                    break;
                }
            }
        }
    }
}
