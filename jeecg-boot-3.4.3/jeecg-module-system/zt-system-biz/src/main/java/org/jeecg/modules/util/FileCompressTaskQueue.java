package org.jeecg.modules.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * 文件压缩任务队列
 * @author 13603
 */
@Slf4j
@Component
public class FileCompressTaskQueue {
    /**
     * 定义一个存储函数执行的阻塞队列
     */
    private final BlockingQueue<Supplier<?>> queue;
    /**
     * 定义一个工作线程，用于处理队列中的任务
     */
    private final Thread worker;
    /**
     * 使用AtomicBoolean来保证线程安全地判断该服务是否正在运行
     */
    private final AtomicBoolean isRunning;
    /**
     * 使用AtomicBoolean来保证线程安全地判断该服务是否处于暂停状态
     */
    private final AtomicBoolean isPaused;

    public FileCompressTaskQueue() {
        this.queue = new LinkedBlockingQueue<>();
        this.isRunning = new AtomicBoolean(true);
        this.isPaused = new AtomicBoolean(false);

        this.worker = new Thread(this::processQueue, "FileCompressTaskQueue-Worker");
        this.worker.start();
        log.info("文件压缩任务队列启动");
    }
    /**
     * 处理队列中的任务
     */
    private void processQueue() {
        while (isRunning.get()) {
            try {
                // 当队列为空时，线程等待
                while (queue.isEmpty() && isRunning.get()) {
                    isPaused.set(true);
                    // 避免过度消耗CPU 单队列为空时休眠2秒 下一秒再监测队列是否不为空
                    Thread.sleep(2000);
                }
                isPaused.set(false);

                // 如果队列不为空，执行任务
                Supplier<?> task = queue.poll();
                if (task != null) {
                    try {
                        log.info("获取一个压缩任务执行，剩余压缩文件的任务队列数量：{}",queue.size());
                        Object result = task.get();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * 添加任务到队列
     */
    public void addTask(Supplier<?> task) {
        if (isRunning.get()) {
            queue.offer(task);
        } else {
            throw new IllegalStateException("文件压缩任务队列处于关闭状态");
        }
    }

    /**
     * 获取队列状态
     */
    public boolean isPaused() {
        return isPaused.get();
    }

    /**
     * 获取队列大小
     */
    public int getQueueSize() {
        return queue.size();
    }

    /**
     * 关闭队列
     */
    public void shutdown() {
        isRunning.set(false);
        worker.interrupt();
    }

}
