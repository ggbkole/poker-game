package org.jeecg.modules.ZtKhBj.util;

import org.jeecg.modules.config.Task;
import org.jeecg.modules.config.TaskData;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 批量上传识别的工具
 * @param <T>
 */
public class FileProcessUtil<T extends Task> {
    /**
     * 保存多个通道的数据
     */
    private final Map<String,ProcessData<T>> map = new HashMap<>();

    private final Consumer<T> taskProcessor;

    /**
     * 管道数量 TODO 管道max
     */
    private Integer max = 60;

    public FileProcessUtil(Consumer<T> taskProcessor,Integer max) {
        this.taskProcessor = taskProcessor;
        this.max = max;
    }



    /**
     * 根据id 获取一个管道
     */
    public ProcessData<T> createProcessDataId(String lineId){
        ProcessData<T> tProcessData = map.get(lineId);
        if (tProcessData == null || tProcessData.getProcessPipeline().isShutdown){
            Integer remaining = remainingCount();
            Integer  consumerCount = remaining.equals(max) ? max/4 : remaining > max/6 ? max/6 : Math.max(max/10,2);
            FileProcessPipeline<T> tFileProcessPipeline = new FileProcessPipeline<T>(lineId,consumerCount,taskProcessor);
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
                    break;
                }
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

    /**
     * 获取通道的数据 如果已经完成那就清除
     * @param lineId
     * @return
     */
    public ProcessData<T> getProcessLineId(String lineId) {
        ProcessData<T> tProcessData = map.get(lineId);
        // 清理数据
        for (Map.Entry<String, ProcessData<T>> item : map.entrySet()) {
            ProcessData<T> value = item.getValue();
            // 如果已经全部完成 那就删除
            if (value.getProcessPipeline().isAllTasksCompleted()){
                map.remove(item.getKey());
            }
        }
        return tProcessData;
    }


    /**
     * 获取全部在识别的数据
     * @return
     */
    public List<ProcessData<T>> getProcessList() {
        Set<String> ids = map.keySet();
        List<ProcessData<T>> list = new ArrayList<>();
        for (String id : ids) {
            ProcessData<T> item = getProcessLineId(id);
            list.add(item);
        }
        return list;
    }



    /**
     * 获取数据Map的数据
     * @return
     */
    public  Map<String,ProcessData<T>> getMapList() {
        return map;
    }



    /**
     * 获取剩余的数量
     * @return
     */
    public Integer remainingCount(){
        Integer total =0;
        // 清理数据
        for (Map.Entry<String, ProcessData<T>> item : map.entrySet()) {
            ProcessData<T> value = item.getValue();
            // 如果已经全部完成 那就删除
            if (value.getProcessPipeline().isAllTasksCompleted()){
                continue;
            }
            total += value.getProcessPipeline().getConsumerCount();
        }
        return max - total;
    }

    /**
     * 删除一个通道
     * @param lineId
     */
    public void removeLine(String lineId){
        ProcessData<T> processData = map.remove(lineId);
        if (processData != null && processData.getProcessPipeline() != null) {
            try {
                processData.getProcessPipeline().shutdown(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }



    /**
     * 关闭所有管道，释放资源
     */
    public void shutdownAll() {
        // 遍历所有管道并关闭
        for (Map.Entry<String, ProcessData<T>> entry : map.entrySet()) {
            FileProcessPipeline<T> pipeline = entry.getValue().getProcessPipeline();
            if (pipeline != null && !pipeline.isShutdown) {
                try {
                    // 等待30秒关闭每个管道
                    pipeline.shutdown(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    // 记录中断日志
                    org.slf4j.LoggerFactory.getLogger(FileProcessUtil.class)
                            .warn("关闭管道{}时被中断", entry.getKey(), e);
                }
            }
        }
        // 清空映射
        map.clear();
    }

}
