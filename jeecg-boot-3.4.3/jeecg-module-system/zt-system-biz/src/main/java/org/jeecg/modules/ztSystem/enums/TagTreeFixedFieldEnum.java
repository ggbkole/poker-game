package org.jeecg.modules.ztSystem.enums;

/**
 * 记录系统配置某些固定字段的枚举
 * @author 13603
 */

public enum TagTreeFixedFieldEnum {
    /**
     * 按钮前缀字段
     */
    BUTTON_PREFIX("prefix", "按钮编码前缀"),
    /**
     * 开关
     */
    OPEN("open", "开关");

    private final String yName;
    private final String zName;

    TagTreeFixedFieldEnum(String yName, String zName){
        this.yName = yName;
        this.zName = zName;
    }

    public String getyName() {
        return yName;
    }

    public String getzName() {
        return zName;
    }

    /**
     * 根据value 获取枚举值
     * @param value
     * @return
     */
    public static TagTreeFixedFieldEnum getTextByValue(String value) {
        for (TagTreeFixedFieldEnum status : TagTreeFixedFieldEnum.values()) {
            if (status.getyName() == value) {
                return status;
            }
        }
        return null;
    }

    /**
     * 检查 值是否存在
     * @param value
     * @return
     */
    public static Boolean checkValueExist(String value) {
        for (TagTreeFixedFieldEnum status : TagTreeFixedFieldEnum.values()) {
            if (status.getyName() == value) {
                return true;
            }
        }
        return false;
    }
}
