package org.jeecg.modules.enums;

/**
 * @author 13603
 */

public enum YnEnum {
    /**
     *
     */
    NO("0", "否"),
    YES("1", "是");

    private final String value;
    private final String text;

    YnEnum(String value, String text) {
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
     * 根据value 获取文本值
     * @param value
     * @return
     */
    public static String getTextByValue(String value) {
        for (YnEnum status : YnEnum.values()) {
            if (status.getValue() == value) {
                return status.getText();
            }
        }
        return "";
    }

    /**
     * 检查 值是否存在
     * @param value
     * @return
     */
    public static Boolean checkValueExist(String value) {
        for (YnEnum status : YnEnum.values()) {
            if (status.getValue() == value) {
                return true;
            }
        }
        return false;
    }
}
