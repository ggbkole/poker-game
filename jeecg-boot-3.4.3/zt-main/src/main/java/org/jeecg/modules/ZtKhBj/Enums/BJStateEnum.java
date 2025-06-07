package org.jeecg.modules.ZtKhBj.Enums;

/**
 * 报价状态枚举
 * @author 13603
 */
public enum BJStateEnum {
    /**
     *
     */
    WBJ("0", "未报价"),
    ZDBJWC("2", "自动报价完成"),
    RGSHWC("3", "人工审核完成");

    private final String value;
    private final String text;

    BJStateEnum(String value, String text) {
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
        for (BJStateEnum status : BJStateEnum.values()) {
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
        for (BJStateEnum status : BJStateEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
