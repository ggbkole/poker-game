package org.jeecg.modules.ZtKhBj.util;

import org.jeecg.modules.config.TaskData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class FileProcessUtil<T extends TaskData> {
    /**
     * 保存多个通道的数据
     */
    private Map<String,ProcessData<T>> map = new HashMap<>();

    private Consumer<T> taskProcessor;

    public FileProcessUtil(Consumer<T> taskProcessor) {
        this.taskProcessor = taskProcessor;
    }

    /**
     * 根据id 获取一个管道
     */
    public  ProcessData<T> createProcessDataId(String lineId){
        ProcessData<T> tProcessData = map.get(lineId);
        if (tProcessData == null){
            FileProcessPipeline<T> tFileProcessPipeline = new FileProcessPipeline<T>(lineId,2,taskProcessor);
            List<T>  list = new ArrayList<>();
            tProcessData = new ProcessData<>();
            tProcessData.setProcessPipeline(tFileProcessPipeline);
            tProcessData.setTaskData(list);
            map.put(lineId,tProcessData);
        }
        int remainingTasks = tProcessData.getProcessPipeline().getRemainingTasks();
        if (remainingTasks <=0){
            tProcessData.setTaskData(new ArrayList<>());
        }
        return tProcessData;
    }

    /**
     *  给指定管道插入一个任务
     * @param lineId
     * @param item
     */
    public void add(String lineId,T item){
        ProcessData<T> processDataId = this.createProcessDataId(lineId);
        FileProcessPipeline<T> pipeLine = processDataId.getProcessPipeline();
        List<T> taskData = processDataId.getTaskData();
        pipeLine.submitTask(item);
        taskData.add(item);
    }

    /**
     * 给指定的管道 停止一个任务
     * @param lineId
     * @param msgId
     */
    public void stop(String lineId,String msgId){
        ProcessData<T> processLineId = this.getProcessLineId(lineId);
        if (processLineId!=null){
            List<T> taskData = processLineId.getTaskData();
            for (T taskDatum : taskData) {
                if (taskDatum.getStop()!=null && !taskDatum.getStop()){
                    continue;
                }
                if (taskDatum.getMsgId().equals(msgId)){
                    taskDatum.setStop(true);
                }
                break;
            }

        }
    }

    /**
     * 停止一个通道
     * @param lineId
     */
    public void stopLine(String lineId){
        ProcessData<T> processLineId = this.getProcessLineId(lineId);
        if (processLineId!=null){
            List<T> taskData = processLineId.getTaskData();
            for (T taskDatum : taskData) {
                if (taskDatum.getStop()!=null && !taskDatum.getStop()){
                    continue;
                }
                taskDatum.setStop(true);
            }

        }
    }




    /**
     * 给指定的管道 删除一个指定的任务
     * @param lineId
     * @param msgId
     */
    public void remove(String lineId,String msgId){
        ProcessData<T> processLineId = this.getProcessLineId(lineId);
        if (processLineId!=null){
            processLineId.getProcessPipeline().clearTasks(msgId);
        }
    }

    public ProcessData<T> getProcessLineId(String lineId) {
        return map.get(lineId);
    }

    /**
     * 删除一个通道
     * @param lineId
     */
    public void removeLine(String lineId){
        map.remove(lineId);
    }

}
