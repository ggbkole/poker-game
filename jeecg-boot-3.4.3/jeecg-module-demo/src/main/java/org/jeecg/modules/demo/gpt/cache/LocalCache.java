package org.jeecg.modules.demo.gpt.cache;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * 高并发本地缓存（带自动过期清理）
 * @author chenrui
 * @date 2024/1/26 20:06
 */
public class LocalCache {
    /**
     * 默认缓存过期时间（5分钟）
     */
    private static final long DEFAULT_TIMEOUT = TimeUnit.MINUTES.toMillis(5);

    /**
     * 缓存清理间隔（5分钟）
     */
    private static final long CLEAN_INTERVAL = TimeUnit.MINUTES.toMillis(5);

    /**
     * 缓存存储结构
     */
    private static final Map<String, CacheEntry> CACHE = new ConcurrentHashMap<>(1024);

    /**
     * 定时清理线程池
     */
    private static final ScheduledExecutorService SCHEDULER = new ScheduledThreadPoolExecutor(
            1,
            new CustomThreadFactory("local-cache-cleaner"),
            new ThreadPoolExecutor.AbortPolicy()
    );

    static {
        // 启动定时清理任务
        SCHEDULER.scheduleAtFixedRate(
                LocalCache::cleanExpired,
                CLEAN_INTERVAL,
                CLEAN_INTERVAL,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * 缓存条目
     */
    private static class CacheEntry {
        final Object value;
        final long expireTime;

        CacheEntry(Object value, long expireTime) {
            this.value = value;
            this.expireTime = expireTime;
        }
    }

    /**
     * 自定义线程工厂
     */
    private static class CustomThreadFactory implements ThreadFactory {
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix;

        CustomThreadFactory(String poolName) {
            namePrefix = poolName + "-";
        }

        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, namePrefix + threadNumber.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    }

    /**
     * 存入缓存（默认过期时间）
     */
    public static void put(String key, Object value) {
        put(key, value, DEFAULT_TIMEOUT);
    }

    /**
     * 存入缓存（自定义过期时间）
     */
    public static void put(String key, Object value, long timeoutMillis) {
        if (key == null || value == null) return;
        CACHE.put(key, new CacheEntry(value, System.currentTimeMillis() + timeoutMillis));
    }

    /**
     * 获取缓存
     */
    public static <T> T get(String key) {
        CacheEntry entry = CACHE.get(key);
        if (entry == null) return null;

        if (System.currentTimeMillis() > entry.expireTime) {
            CACHE.remove(key);
            return null;
        }
        return (T) entry.value;
    }

    /**
     * 移除缓存
     */
    public static void remove(String key) {
        CACHE.remove(key);
    }

    /**
     * 清理过期缓存
     */
    private static void cleanExpired() {
        long currentTime = System.currentTimeMillis();
        Iterator<Map.Entry<String, CacheEntry>> it = CACHE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, CacheEntry> entry = it.next();
            if (entry.getValue().expireTime < currentTime) {
                it.remove();
            }
        }
    }

    /**
     * 安全关闭缓存系统
     */
    public static void shutdown() {
        try {
            SCHEDULER.shutdown();
            if (!SCHEDULER.awaitTermination(5, TimeUnit.SECONDS)) {
                SCHEDULER.shutdownNow();
            }
        } catch (InterruptedException e) {
            SCHEDULER.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
