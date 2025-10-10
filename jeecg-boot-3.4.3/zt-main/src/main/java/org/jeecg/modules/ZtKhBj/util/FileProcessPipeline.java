package org.jeecg.modules.ZtKhBj.util;

import lombok.Getter;
import org.jeecg.modules.config.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class FileProcessPipeline<T extends Task> {
    @Getter
    private final String id;

    private static final Logger logger = LoggerFactory.getLogger(FileProcessPipeline.class);
    public boolean isShutdown = false;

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
        // 使用自定义线程工厂，便于识别线程来源
        this.consumerPool = Executors.newFixedThreadPool(this.consumerCount,
                new ThreadFactory() {
                    private final AtomicInteger threadNumber = new AtomicInteger(1);

                    @Override
                    public Thread newThread(Runnable r) {
                        Thread thread = new Thread(r, "FileProcessPipeline-" + id + "-thread-" + threadNumber.getAndIncrement());
                        thread.setDaemon(false); // 非守护线程
                        return thread;
                    }
                }
        );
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
        if (isShutdown) {
            throw new IllegalStateException("管道已关闭，不能提交新任务");
        }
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
                                successEnd();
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
                                successEnd();
                            }
                        }
                    }
                }
            }catch (InterruptedException e) {
                // 重新设置中断状态
                Thread.currentThread().interrupt();
                logger.info("消费者线程被中断: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                logger.error("消费者线程异常终止", e);
            }
        }
    }

    /**
     * 关闭管道，释放资源
     * @param timeout 等待超时时间
     * @param unit 时间单位
     * @return 是否成功关闭
     * @throws InterruptedException 中断异常
     */
    public boolean shutdown(long timeout, TimeUnit unit) throws InterruptedException {
        if (isShutdown) {
            return true;
        }
        isShutdown = true;
        logger.info("开始关闭文件处理管道: {}", id);
        // 清除队列中未处理的任务
        clearAllTasks();
        // 尝试优雅关闭线程池
        consumerPool.shutdown();

        // 等待指定时间让线程结束
        if (consumerPool.awaitTermination(timeout, unit)) {
            logger.info("文件处理管道成功关闭: {}", id);
            return true;
        }

        // 强制关闭仍在运行的线程
        List<Runnable> remaining = consumerPool.shutdownNow();
        logger.warn("文件处理管道强制关闭，仍有{}个任务未执行: {}", remaining.size(), id);
        return false;
    }

    /**
     * 销毁管道
     */
    public void successEnd() {
        logger.info("全部执行完毕销毁消费者线程开始: {}", id);
        if (success != null) {
            success.run();
        }
        try {
            shutdown(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        logger.info("全部执行完毕销毁消费者线程结束: {}", id);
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
                successEnd();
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
                    successEnd();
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
