package org.jeecg.modules.commonTj.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * %Y：四位数的年份（例如，2023）
 * %y：两位数的年份（例如，23）
 * %m：两位数的月份（01 到 12）
 * %c：月份（1 到 12）
 * %d：两位数的日（01 到 31）
 * %e：日（1 到 31），不带前导零
 * %H：两位数的小时（00 到 23）
 * %k：小时（0 到 23），不带前导零
 * %i：两位数的分钟（00 到 59）
 * %s：两位数的秒（00 到 59）
 * %p：AM 或 PM
 * %r：时间，12 小时制（hh:mm:ss AM 或 PM）
 * %T：时间，24 小时制（hh:mm:ss）
 * %j：一年中的第几天（001 到 366）
 * %U：一年中的第几周（00 到 53），星期天为每周的第一天
 * %w：星期几（0 = 星期天，1 = 星期一，...，6 = 星期六）
 * %D：带有前导零的月份中的第几天（001 到 366）
 * %x：年份，四位数字，其值等于 %Y（例如，2023）
 * %y：年份，两位数字（例如，23）
 * 你可以组合这些格式符来创建自定义的日期和时间格式。例如：
 *
 * DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s')：生成格式为“年-月-日 时:分:秒”的字符串。
 * DATE_FORMAT(create_time, '%d/%m/%Y')：生成格式为“日/月/年”的字符串。
 * DATE_FORMAT(create_time, '%W, %M %d, %Y')：生成格式为“星期名, 月份名 日, 年”的字符串。
 *
 * @author 13603
 */

public enum FormatEnum {
    /**
     * 时间格式化 '%Y-%m-%d'
     */
    DATE_FORMAT("DATE_FORMAT", "时间格式化"),

    /**
     * 年
     */
    YEAR("YEAR", "年"),

    /**
     * 周
     */
    WEEK("WEEK", "周"),
    /**
     * 月
     */
    MONTH("MONTH", "月"),

    /**
     * 季度
     */
    QUARTER("QUARTER", "季度");

    private final String value;
    private final String text;

    FormatEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public String getValue() {
        return value;
    }

    public String getText() {
        return text;
    }

    /**
     * 根据类型拼接格式化字符串
     * @param fieldName
     * @return
     */
    public String getFormat(String fieldName,String forMatStr){
        String name = " as "+this.getFormatName(fieldName)+" ";
        String format="";
        String value = this.getValue().toLowerCase();
        if (this.equals(FormatEnum.DATE_FORMAT)){
            format = value+"("+fieldName+", '"+forMatStr+"')"+name;
        }else {
            format =value+"("+fieldName+")"+name;
        }
        // 转小写
        return format;
    }

    public String getFormatName(String fieldName){
        return (fieldName+"_"+this.value).toLowerCase();
    }


    /**
     * 根据枚举常量的值（value）获取对应的枚举实例
     *
     * @param value 枚举常量的值
     * @return 对应的枚举实例，如果找不到则返回null
     */
    public static FormatEnum getEnumByValue(String value) {
        for (FormatEnum item : FormatEnum.values()) {
            if (item.getValue().equals(value)) {
                return item;
            }
        }
        return null;
    }

    public static String getString(){
        List<String> list = new ArrayList<>();
        for (FormatEnum item : FormatEnum.values()) {
            list.add(item.getValue()+":"+item.getText()+";");
        }
        return list.toString();
    }
}
