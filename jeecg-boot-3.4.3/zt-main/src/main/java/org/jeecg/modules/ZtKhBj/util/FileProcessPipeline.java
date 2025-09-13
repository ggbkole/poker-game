package org.jeecg.modules.ZtKhBj.util;

import lombok.Getter;
import org.jeecg.modules.config.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class FileProcessPipeline<T extends Task> {
    @Getter
    private final String id;

    // 任务队列，存储未识别的文件处理任务
    private final BlockingQueue<T> taskQueue;
    // 消费者线程池
    private final ExecutorService consumerPool;
    // 消费者数量
    @Getter
    private final int consumerCount;
    // 剩余任务计数器
    private final AtomicInteger remainingTasks = new AtomicInteger(0);
    // 全部完成回调
    private Runnable success;

    // 任务处理器
    private final Consumer<T> taskProcessor;





    /**
     * 构造函
     * @param consumerCount 消费者数量
     * @param processor 任务处理器
     */
    public FileProcessPipeline(String id, int consumerCount, Consumer<T> processor) {
        this.id = id;
        this.taskQueue = new LinkedBlockingQueue<>();
        this.consumerCount = Math.max(1, consumerCount); // 至少1个消费者
        this.consumerPool = Executors.newFixedThreadPool(this.consumerCount);
        this.taskProcessor = processor;
        initConsumers();
    }

    /**
     * 初始化消费者
     */
    private void initConsumers() {
        for (int i = 0; i < consumerCount; i++) {
            consumerPool.submit(new ConsumerWorker());
        }
    }

    /**
     * 提交任务到管道
     * @param task 待处理的文件信息任务
     * @throws InterruptedException 线程中断异常
     * @throws IllegalStateException 管道已销毁时抛出
     */
    public void submitTask(T task) {
        try {
            taskQueue.put(task);
            remainingTasks.incrementAndGet();
        } catch (Exception e) {

        }
    }

    /**
     * 消费者工作线程
     */
    private class ConsumerWorker implements Runnable {
        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // 取出未识别的任务
                    T task = taskQueue.poll(1, TimeUnit.SECONDS);
                    if (task != null) {
                        // 如果是被停止了 就跳过
                        if (task.getStop()!=null && task.getStop()){
                            // 减少剩余任务计数
                            int remaining = remainingTasks.decrementAndGet();
                            // 检查是否所有任务都已完成
                            if (remaining == 0 && taskQueue.isEmpty()) {
                                success();
                            }
                            continue;
                        }
                        try {
                            //task.setStop(false);
                            // 处理任务
                            taskProcessor.accept(task);
                        } catch (Exception e) {
                            // 记录日志，但不要重新抛出异常
                            System.err.println("任务处理失败: " + e.getMessage());
                            e.printStackTrace();
                        }  finally {
                            task.setStop(false);
                            // 减少剩余任务计数
                            int remaining = remainingTasks.decrementAndGet();
                            // 检查是否所有任务都已完成
                            if (remaining == 0 && taskQueue.isEmpty()) {
                                success();
                            }
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 销毁管道
     */
    public void success() {
        if (success != null) {
            success.run();
        }
    }


    public void setOnDestroy(Runnable success) {
        this.success = success;
    }

    /**
     * 检查是否所有任务都已完成
     * @return 所有任务完成返回true，否则返回false
     */
    public boolean isAllTasksCompleted() {
        return taskQueue.isEmpty() && remainingTasks.get() == 0;
    }

    /**
     * 获取当前队列大小
     * @return 队列中的任务数量
     */
    public int getQueueSize() {
        return taskQueue.size();
    }


    /**
     * 清除所有任务
     * @return 被清除的所有任务列表
     */
    public List<T> clearAllTasks() {
        List<T> allTasks = new ArrayList<>();
        // 使用同步块确保操作的原子性
        synchronized (taskQueue) {
            // 取出所有任务
            taskQueue.drainTo(allTasks);
            // 调整剩余任务计数器
            if (!allTasks.isEmpty()) {
                remainingTasks.addAndGet(-allTasks.size());
                // 触发完成逻辑
                success();
            }
        }
        return allTasks;
    }

    /**
     * 清楚一个
     * @param msgId
     * @return
     */
    public T clearTasks(String msgId) {
        List<T> removedTasks = new ArrayList<>();
        // 使用同步块确保操作的原子性
        synchronized (taskQueue) {
            T oneTask = null;
             taskQueue.removeIf(item -> {
                Task task = (Task) item;
                if (task.getMsgId().equals(msgId)){
                    removedTasks.add(item);
                    return true;
                }
                return false;
            });

            // 调整剩余任务计数器
            if (!removedTasks.isEmpty()) {
                remainingTasks.addAndGet(-removedTasks.size());
                // 如果所有任务都被清除，触发完成逻辑
                if (isAllTasksCompleted()) {
                    success();
                }
            }
        }
        return removedTasks.get(0);
    }


    /**
     * 获取剩余任务数量
     * @return 剩余任务数量
     */
    public int getRemainingTasks() {
        return remainingTasks.get();
    }


}
