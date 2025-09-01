package org.jeecg.modules.bjConfig.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 订单号生成
 */
public class OrderNumberGenerator {
    // 日期格式，生成14位时间戳(年月日时分秒)
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");
    // 随机数生成器
    private static final Random RANDOM = new Random();
    // 锁对象，保证多线程环境下的唯一性
    private static final Lock LOCK = new ReentrantLock();

    /**
     * 生成唯一订单号
     * @return 20位唯一订单号
     */
    public static String generateOrderNumber() {
        try {
            // 加锁确保并发安全
            LOCK.lock();
            // 1. 生成时间戳部分(14位)
            String timestamp = DATE_FORMAT.format(new Date());
            // 2. 生成6位随机数
            // 生成100000到999999之间的随机数，保证是6位
            int randomNum = RANDOM.nextInt(900000) + 100000;
            String randomStr = String.valueOf(randomNum);
            // 3. 组合时间戳和随机数，形成20位订单号
            return timestamp + randomStr;
        } finally {
            // 释放锁
            LOCK.unlock();
        }
    }
}
