package org.jeecg.modules.ZtKhBj.Enums;

/**
 * @author 13603
 */
public enum BjlxEnum {
    /**
     *
     */
    CL("cl", "材料"),
    RCL("rcl", "热处理"),
    BMCL("bmcl", "表面处理");

    private final String value;
    private final String text;

    BjlxEnum(String value, String text) {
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
        for (BjlxEnum status : BjlxEnum.values()) {
            if (status.getValue().equals(value)) {
                return status.getText();
            }
        }
        return "";
    }


    public static BjlxEnum getFyTypeEnumByValue(String value) {
        for (BjlxEnum status : BjlxEnum.values()) {
            if (status.getValue().equals(value)) {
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
        for (BjlxEnum status : BjlxEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
