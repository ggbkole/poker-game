package org.jeecg.modules.commonTj.enums;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 13603
 */

public enum OperateEnum {
    /**
     * 计数操作
     */
    COUNT("COUNT", "计数"),
    /**
     * 求和操作
     */
    SUM("SUM", "求和"),
    /**
     * 求平均操作
     */
    AVG("AVG", "求平均"),
    /**
     * 求最大操作
     */
    MAX("MAX", "求最大"),
    /**
     * 求最小操作
     */
    MIN("MIN", "求最小");

    private final String value;
    private final String text;

    OperateEnum(String value, String text) {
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
    public String getFormat(String fieldName){
        String name = " AS "+this.getFormatName(fieldName)+" ";
        String format="";
        if (this.equals(OperateEnum.COUNT)){
            if (StringUtils.isBlank(fieldName)){
                fieldName="1";
            }
            format = this.getValue()+"("+fieldName+")"+name;
        }else {
            format =this.getValue()+"("+fieldName+")"+name;
        }
        // 转小写
        return format.toLowerCase();
    }

    public String getFormatName(String fieldName){
        String name = fieldName+"_"+this.value;
        if (StringUtils.isBlank(fieldName)){
            name = this.value;
        }
        return name.toLowerCase();
    }



    /**
     * 根据枚举常量的值（value）获取对应的枚举实例
     *
     * @param value 枚举常量的值
     * @return 对应的枚举实例，如果找不到则返回null
     */
    public static OperateEnum getEnumByValue(String value) {
        for (OperateEnum operateEnum : OperateEnum.values()) {
            if (operateEnum.getValue().equals(value)) {
                return operateEnum;
            }
        }
        return null;
    }
    public static String getString(){
        List<String> list = new ArrayList<>();
        for (OperateEnum operateEnum : OperateEnum.values()) {
            list.add(operateEnum.getValue()+":"+operateEnum.getText()+";");
        }
       return list.toString();
    }

}
