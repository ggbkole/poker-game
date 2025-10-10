package org.jeecg.modules.ZtKhBj.util;
import org.jeecg.modules.config.TaskRecognize;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 批量重新识别更新数据的工具
 */
public class RecognizeProcessUtil {

    ProcessData<TaskRecognize>  processData;

    private final Consumer<TaskRecognize> taskProcessor;
    private Integer max = 18;
    /**
     * 构造函数
     * @param taskProcessor
     */
    public RecognizeProcessUtil(Consumer<TaskRecognize> taskProcessor,Integer max) {
        this.taskProcessor = taskProcessor;
        processData  = new ProcessData<>();
        processData.setProcessPipeline(null);
        processData.setTaskData(new ArrayList<>());
        this.max = max;
    }

    /**
     * 增加一个任务执行
     * @param item
     */
    public void add(TaskRecognize item){
        List<TaskRecognize> taskData = getList();
        FileProcessPipeline<TaskRecognize> pipeLine = processData.getProcessPipeline();
        pipeLine.submitTask(item);
        taskData.add(item);
    }

    /**
     * 获取识别的列表
     * @return
     */
    public List<TaskRecognize> getList(){
        FileProcessPipeline<TaskRecognize> pipeLine = processData.getProcessPipeline();
        // 如果全部已经完成
        if (pipeLine ==null || pipeLine.isAllTasksCompleted()){
            FileProcessPipeline<TaskRecognize> tFileProcessPipeline = new FileProcessPipeline<>("1", max,taskProcessor);
            processData.setProcessPipeline(tFileProcessPipeline);
            processData.setTaskData(new ArrayList<>());
        }
        return processData.getTaskData();
    }


    /**
     * 直接停止一个重新识别任务
     * @param msgId
     */
    public void stop(String msgId){
        ProcessData<TaskRecognize> processLineId = processData;
        if (processLineId==null){
          return;
        }
        List<TaskRecognize> taskDataList = processLineId.getTaskData();
        for (TaskRecognize taskDatum : taskDataList) {
            if (taskDatum.getStop()!=null && !taskDatum.getStop()){
                continue;
            }
            if (taskDatum.getMsgId().equals(msgId)){
                taskDatum.setStop(true);
                remove(msgId);
                break;
            }
        }
    }


    /**
     * 给指定的管道 删除一个指定的任务
     * @param msgId
     */
    public void remove(String msgId){
        ProcessData<TaskRecognize> processLineId = processData;
        if (processLineId!=null){
            processLineId.getProcessPipeline().clearTasks(msgId);
        }
        List<TaskRecognize> taskData = null;
        if (processLineId != null) {
            taskData = processLineId.getTaskData();
        }

        TaskRecognize temp = new TaskRecognize();
        temp.setMsgId(msgId);
        if (taskData != null) {
            taskData.remove(temp);
        }
    }

    /**
     * 删除所有的任务
     */
    public void removeAll(){
        List<TaskRecognize> taskData = processData.getTaskData();
        for (TaskRecognize taskDatum : taskData) {
            remove(taskDatum.getMsgId());
        }
    }

    /**
     * 关闭所有管道，释放资源
     */
    public void shutdownAll() {
        FileProcessPipeline<TaskRecognize> pipeline = processData.getProcessPipeline();
        if (pipeline != null && !pipeline.isShutdown) {
            try {
                // 等待30秒关闭每个管道
                pipeline.shutdown(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // 记录中断日志
                org.slf4j.LoggerFactory.getLogger(RecognizeProcessUtil.class)
                        .warn("重新识别关闭管道时被中断", e);
            }
        }
    }


}
