package org.jeecg.modules.ztSystem.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 工作日 工作时间工具类
 * @author 13603
 */
@Component
@Slf4j
public class WorkDateTimeUtil {
    /**
     * 假期（工作日）工具类，可配置
     */
    @Autowired
    private HolidayUtil holidayUtil;

    /**
     * 工作时间范围
     */
    private static final List<String> WORK_TIME = Arrays.asList("08:00:00-12:00:00", "14:00:00-18:00:00");

    /**
     * 检查是否是工作时间
     * @param date
     * @return
     */
    public Boolean checkWorkTime(Date date){
        Boolean aBoolean = holidayUtil.checkWorkDay(date);
        if (!aBoolean){
            return false;
        }
        // 如果是工作日 判断时间是否在所在工作时间内
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String currentTime = sdf.format(date);
        for (String timeRange : WORK_TIME) {
            String[] range = timeRange.split("-");
            String start = range[0];
            String end = range[1];
            if (currentTime.compareTo(start) >= 0 && currentTime.compareTo(end) <= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取假期工具类，可以判断时间是否是工作日，偏移n个工作日的方法 具体查看内部实现
     * @return
     */
    public HolidayUtil getHolidayUtil() {
        return holidayUtil;
    }
}
