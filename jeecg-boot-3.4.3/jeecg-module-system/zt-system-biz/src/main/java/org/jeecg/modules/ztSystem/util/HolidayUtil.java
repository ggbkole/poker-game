package org.jeecg.modules.ztSystem.util;

import cn.hutool.core.date.DateUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.ztSystem.entity.ZtCnCalendar;
import org.jeecg.modules.ztSystem.enums.HolidayEnum;
import org.jeecg.modules.ztSystem.mapLayer.entity.LineStringGeometry;
import org.jeecg.modules.ztSystem.service.IZtCnCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 优化添加多个年份的数据，目前只是当前年
 * 假期工具类 RestUtil
 * @author 13603
 */
@Component
@Slf4j
public class HolidayUtil {

    @Data
    public static class CalendarYear{
        // 年份
        Integer year;
        // 法定假期列表
        List<Date> holidayList = new ArrayList<>();
        // 正常日历的放假列表
        List<Date> notWorkDayList = new ArrayList<>();
        // 补班列表
        List<Date> badDayList =new ArrayList<>();
        // 调休的列表
        List<Date> txDayList =new ArrayList<>();
    }

    /**
     * 默认构造函数 默认采取日历的放假模式
     */
    public HolidayUtil() {
    }
    /**
     * 通过一个 一个日期判断是否放假 的函数来构造假期工具
     * @param checkWorkDayFun
     */
    public HolidayUtil(BiFunction<CalendarYear, Date,Boolean> checkWorkDayFun) {
        this.checkWorkDayFun = checkWorkDayFun;
    }

    /**
     * 通过枚举搭配组合 来配置放假规则
     * @param enums
     */
    public HolidayUtil(HolidayEnum ...enums) {
        List<HolidayEnum> holidayEnums = new ArrayList<>(Arrays.asList(enums));
        List<HolidayEnum> finalHolidayEnums = holidayEnums.stream().distinct().collect(Collectors.toList());
        this.checkWorkDayFun=((calendarYear, date) -> {
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(date);

            int dayOfWeek = startCal.get(Calendar.DAY_OF_WEEK);
            // 如果是法定节假日 就一定得放假
            if (finalHolidayEnums.contains(HolidayEnum.STATUTORY_HOLI_DAY)){
                List<Date> statutoryHolidayList = calendarYear.getHolidayList();
                boolean b = HolidayUtil.containsDate(statutoryHolidayList, date);
                if (b){
                    return false;
                }
            }
            // 如果选择了调休的放假
            if (finalHolidayEnums.contains(HolidayEnum.TX_DAY)){
                List<Date> txDayList = calendarYear.getTxDayList();
                boolean b = HolidayUtil.containsDate(txDayList, date);
                if (b){
                    return false;
                }
            }

            // 如果选择了 补班得上班
            if (finalHolidayEnums.contains(HolidayEnum.BAD_DAY)){
                List<Date> badDayList = calendarYear.getBadDayList();
                boolean b = HolidayUtil.containsDate(badDayList, date);
                if (b){
                    return true;
                }
            }
            // 如果设置了周六是否放假
            if (finalHolidayEnums.contains(HolidayEnum.SATURDAY) && Calendar.SATURDAY==dayOfWeek){
                return false;
            }
            if (finalHolidayEnums.contains(HolidayEnum.SUNDAY) && Calendar.SUNDAY==dayOfWeek){
                return false;
            }
            return true;
        });
    }

    /**
     * 数据来源Service
     */
    private static IZtCnCalendarService staticZtCnCalendarService;

    /**
     * 每年 假期 补班数据缓存
     */
    private static Map<Integer,CalendarYear> calendarMap =new HashMap<>();

    @Autowired
    private IZtCnCalendarService ztCnCalendarService;

    /**
     * 函数式接口 判断是一个工作日的接口
     */
    private BiFunction<CalendarYear,Date,Boolean> checkWorkDayFun;


    /**
     * 初始化并获取 当年 法定假期列表 和 补班列表 和正常日历 工作时间和非工作时间
     */
    @PostConstruct
    public void init() {
        HolidayUtil.staticZtCnCalendarService = ztCnCalendarService;
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        // 默认获取当前年的数据 加入缓存中
        CalendarYear calendarYear = getCalendarYear(currentYear);
    }

    /**
     * 获取当前年的缓存数据，若没有就在线请求，再没有就没有
     * @return
     */
    private CalendarYear getCalendarYear(int year){
        CalendarYear CalendarItem = calendarMap.get(year);
        if (CalendarItem!=null){
            return CalendarItem;
        }
        // 若没有
        List<ZtCnCalendar> yearDateList = HolidayUtil.staticZtCnCalendarService.getOnlineListByYear(year);
        CalendarYear calendarYear = new CalendarYear();
        calendarYear.setYear(year);
        // 节假日列表
        List<Date> holidayList = yearDateList.stream().filter(item -> item.getStatutory()!=null && item.getStatutory() == 1).map(ZtCnCalendar::getDayDate).collect(Collectors.toList());
        // 补班列表
        List<Date>  badDayList = yearDateList.stream().filter(item -> item.getBadDay()!=null && item.getBadDay() == 1).map(ZtCnCalendar::getDayDate).collect(Collectors.toList());
        // 非工作日
        List<Date>  notWorkDayList = yearDateList.stream().filter(item -> item.getStatus()!=null && item.getStatus() == 2).map(ZtCnCalendar::getDayDate).collect(Collectors.toList());
        // 调休列表
        List<Date> txDayList = yearDateList.stream().filter(item -> item.getStatus() == 2)
                .filter(item -> item.getStatutory() == null)
                .filter(item -> item.getWeekDay() < 6).map(ZtCnCalendar::getDayDate)
                .collect(Collectors.toList());

        calendarYear.setHolidayList(holidayList);
        calendarYear.setBadDayList(badDayList);
        calendarYear.setNotWorkDayList(notWorkDayList);
        calendarYear.setTxDayList(txDayList);
        calendarMap.put(year,calendarYear);
        return calendarYear;
    }



    /**
     * 返回列表中的工作日
     * @return
     */
    public List<Date> getWorkDate(List<Date> list){
        return list.stream().filter(this::checkWorkDay).collect(Collectors.toList());
    }

    /**
     * 返回开始结束 范围内的工作日
     * @return
     */
    public List<Date> getWorkDate(Date start,Date end){
        List<Date> datesBetween = getDatesBetween(start, end);
        return getWorkDate(datesBetween);
    }
    /**
     * 返回列表中的非工作日
     * @return
     */
    public List<Date> getNotWorkDate(List<Date> list){
        return list.stream().filter(item->!checkWorkDay(item)).collect(Collectors.toList());
    }

    /**
     * 返回列表中的非工作日
     * @return
     */
    public List<Date> getNotWorkDate(Date start,Date end){
        List<Date> datesBetween = getDatesBetween(start, end);
        return getNotWorkDate(datesBetween);
    }

    /**
     * 给一个日期 是否是工作日则不变 否则不是工作日回去下一个工作日
     * @return
     */
    public Date getWorkDay(Date date) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(date);
        if (checkWorkDay(date)){
            return date;
        }
        while (!checkWorkDay(startCal.getTime())) {
            startCal.add(Calendar.DATE, 1);
        }
        return startCal.getTime();
    }


    /**
     * 获取偏移n天工作日的方法
     * @param start 起始日期
     * @param days 偏移的工作日数量，可以为正数或负数
     * @return 偏移后的日期
     */
    public Date offsetWorkDay(Date start, int days) {
        if (days == 0) {
            return start;
        }
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(start);
        int direction = days > 0 ? 1 : -1;
        int remainingDays = Math.abs(days);
        while (remainingDays > 0 || !checkWorkDay(startCal.getTime())) {
            startCal.add(Calendar.DATE, direction);
            if (checkWorkDay(startCal.getTime())) {
                remainingDays--;
            }
        }
        return startCal.getTime();
    }

    /**
     * 检查是否工作日
     * @param comDate
     * @return
     */
    public Boolean checkWorkDay(Date comDate){
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(comDate);
        int year = startCal.get(Calendar.YEAR);
        CalendarYear calendarYear = getCalendarYear(year);
        if (this.checkWorkDayFun==null){
            // 非工作日列表
            List<Date> notWorkDayList = calendarYear.getNotWorkDayList();
            return !containsDate(notWorkDayList, comDate);
        }
        return this.checkWorkDayFun.apply(calendarYear,comDate);
    }


    /**
     * 判断时间列表是否包含 某一天的数据
     * @param list
     * @param targetDate
     * @return
     */
    public static boolean containsDate(List<Date> list , Date targetDate) {
        LocalDate targetLocalDate = targetDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return list.stream().map(date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                .anyMatch(localDate -> localDate.equals(targetLocalDate));
    }

    /**
     * 检查是否是双休日
     * @param comDate
     * @return
     */
    public static boolean checkSxDay(Date comDate){
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(comDate);
        int dayOfWeek = startCal.get(Calendar.DAY_OF_WEEK);
        // 判断是否 周六日
        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY){
            return true;
        }
        return false;
    }


    /**
     * 获取从开始日期到结束日期的所有日期列表
     * @param start 开始日期
     * @param end 结束日期
     * @return 日期列表
     */
    public static List<Date> getDatesBetween(Date start, Date end) {
        List<Date> result = new ArrayList<>();
        Calendar tempStart = Calendar.getInstance();
        tempStart.setTime(start);
        Calendar tempEnd = Calendar.getInstance();
        tempEnd.setTime(end);

        // 重置时间为当天的开始（00:00:00）
        resetTimeToMidnight(tempStart);
        resetTimeToMidnight(tempEnd);

        while (!tempStart.after(tempEnd)) {
            result.add(tempStart.getTime());
            tempStart.add(Calendar.DAY_OF_YEAR, 1);
        }
        return result;
    }

    private static void resetTimeToMidnight(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }





}
