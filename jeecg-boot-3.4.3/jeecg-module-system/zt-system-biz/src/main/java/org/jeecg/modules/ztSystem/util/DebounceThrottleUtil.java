package org.jeecg.modules.ztSystem.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 * 防抖节流工具类 包含三类方法
 * debounce  防抖在指定延迟的的时间内 重复触发只执行最后一次
 * throttle  节流在指定时间内只触发一次，（假设设定10秒内只触发一次  第一秒触发就直接执行 第二秒触发的函数会被直接丢弃）
 * throttleEnd 节流在指定时间内只触发一次，但是如果在未来的指定时间内未在继续触发，则最后一次丢弃的执行函数会在间隔时间继续触发，
 *         （假设设定10秒内只触发一次  第一秒触发就直接执行 第二秒触发的函数不直接丢弃,如果用户在设定的时间内无继续调用，则该函数会在一段时间后执行）
 * @author 13603
 */
@Component
public class DebounceThrottleUtil {

    /**
     *   用于调度延迟任务的线程池
     */
    private final ScheduledExecutorService scheduler;
    /**
     * 存储防抖任务的映射，键是任务标识，值是调度的未来任务
     */
    private final ConcurrentHashMap<String, ScheduledFuture<?>> debounceMap = new ConcurrentHashMap<>();
    /**
     * 存储节流任务最后执行时间的映射，键是任务标识，值是最后执行的时间戳
     */
    private final ConcurrentHashMap<String, Long> throttleMap = new ConcurrentHashMap<>();

    @Autowired
    public DebounceThrottleUtil(ScheduledExecutorService scheduler) {
        this.scheduler = scheduler;
    }

    /**
     * 执行防抖操作。
     * 在指定的延迟时间内，如果方法被再次调用，之前的调用会被取消。
     *
     * @param key    操作的唯一标识
     * @param delay  延迟时间
     * @param unit   时间单位
     * @param runnable 要执行的操作
     */
    public void debounce(String key, long delay, TimeUnit unit, Runnable runnable) {
        ScheduledFuture<?> existing = debounceMap.get(key);
        if (existing != null) {
            existing.cancel(false);
        }
        ScheduledFuture<?> future = scheduler.schedule(() -> {
            try {
                runnable.run();
            } finally {
                debounceMap.remove(key);
            }
        }, delay, unit);

        debounceMap.put(key, future);
    }

    /**
     * 执行防抖操作。
     * 在指定的延迟时间内，如果方法被再次调用，之前的调用会被取消。
     * @param key    操作的唯一标识
     * @param delay  延迟时间（单位秒）
     * @param runnable 要执行的操作
     */
    public void debounce(String key, long delay, Runnable runnable){
        this.debounce(key,delay,TimeUnit.SECONDS,runnable);
    }

    /**
     * 执行节流操作。
     * 在指定的时间间隔内，方法最多执行一次。
     *
     * @param key      操作的唯一标识
     * @param interval 时间间隔
     * @param unit     时间单位
     * @param supplier 要执行的操作，返回一个结果
     * @param <T>      返回结果的类型
     * @return 操作的结果，如果被节流则返回null
     */
    public <T> T throttle(String key, long interval, TimeUnit unit, Supplier<T> supplier) {
        long currentTime = System.currentTimeMillis();
        Long lastExecutionTime = throttleMap.get(key);

        if (lastExecutionTime == null || currentTime - lastExecutionTime >= unit.toMillis(interval)) {
            throttleMap.put(key, currentTime);
            return supplier.get();
        }

        return null;
    }
    /**
     * 执行节流操作。
     * 在指定的时间间隔内，方法最多执行一次。
     *
     * @param key      操作的唯一标识
     * @param interval 时间间隔(单位秒)
     * @param supplier 要执行的操作，返回一个结果
     * @param <T>      返回结果的类型
     * @return 操作的结果，如果被节流则返回null
     */
    public <T> T throttle(String key, long interval, Supplier<T> supplier){
        return this.throttle(key,interval,TimeUnit.SECONDS,supplier);
    }

    /**
     * 执行节流操作。
     * 在指定的时间间隔内，方法执行一次，当连续的时间不连续的最后一次也会被执行
     * @param key      操作的唯一标识
     * @param interval 时间间隔
     * @param unit     时间单位
     * @param supplier 要执行的操作，返回一个结果
     * @param <T>      返回结果的类型
     * @return 操作的结果，如果被节流则返回null
     */
    public <T> T throttleEnd(String key, long interval,TimeUnit unit,Supplier<T> supplier){
        long currentTime = System.currentTimeMillis();
        // 加入调用方法的时间
        Long lastExecutionTime = throttleMap.get(key);
        if (lastExecutionTime == null || currentTime - lastExecutionTime >= unit.toMillis(interval)) {
            throttleMap.put(key, currentTime);
            // 执行了就弄掉防抖的
            ScheduledFuture<?> existing = debounceMap.get(key);
            if (existing != null) {
                existing.cancel(false);
            }
            //System.out.println("我是节流方法执行。。。"+System.currentTimeMillis());
            return supplier.get();
        }
        this.debounce(key,interval,unit, ()->{
            //System.out.println("我是防抖方法执行。。。"+System.currentTimeMillis());
            throttleMap.put(key, System.currentTimeMillis());
            supplier.get();
        });
        return null;
    }

    /**
     * 执行节流操作。
     * 在指定的时间间隔内，方法执行一次，当连续的时间不连续的最后一次也会被执行
     * @param key      操作的唯一标识
     * @param interval 时间间隔(单位秒)
     * @param supplier 要执行的操作，返回一个结果
     * @param <T>      返回结果的类型
     * @return 操作的结果，如果被节流则返回null
     */
    public <T> T throttleEnd(String key, long interval, Supplier<T> supplier){
        return this.throttleEnd(key,interval,TimeUnit.SECONDS,supplier);
    }



    /**
     * 清除特定key的防抖操作。
     *
     * @param key 操作的唯一标识
     */
    public void clearDebounce(String key) {
        ScheduledFuture<?> future = debounceMap.remove(key);
        if (future != null) {
            future.cancel(false);
        }
    }

    /**
     * 清除特定key的节流记录。
     *
     * @param key 操作的唯一标识
     */
    public void clearThrottle(String key) {
        throttleMap.remove(key);
    }

    /**
     * 清除所有的防抖和节流记录。
     */
    public void clearAll() {
        debounceMap.forEach((key, future) -> future.cancel(false));
        debounceMap.clear();
        throttleMap.clear();
    }

    @PreDestroy
    public void destroy() {
        clearAll();
    }
}
