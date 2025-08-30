package org.jeecg.modules.order.Enums;

public enum OrderShTypeEnums {

    /**
     *
     */
    FB("fb", "发布审核"),
    QRGYS("qrgys", "确认供应商审核");


    private final String value;
    private final String text;

    OrderShTypeEnums(String value, String text) {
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
    public static OrderShTypeEnums getByValue(String value) {
        for (OrderShTypeEnums status : OrderShTypeEnums.values()) {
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
        for (OrderShTypeEnums status : OrderShTypeEnums.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
