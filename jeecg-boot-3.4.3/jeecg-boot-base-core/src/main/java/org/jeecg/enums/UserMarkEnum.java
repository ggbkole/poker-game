package org.jeecg.enums;

/**
 * @author 13603
 */

public enum UserMarkEnum {
    /**
     *
     */
    INSIDE("inside", "内部"),
    OUTSIDE("outside", "外部");

    private final String value;
    private final String text;

    UserMarkEnum(String value, String text) {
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
        for (UserMarkEnum status : UserMarkEnum.values()) {
            if (status.getValue().equals(value)) {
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
        for (UserMarkEnum status : UserMarkEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
