package org.jeecg.modules.enums;

/**
 * webSocket 链接平台类型
 * @author 13603
 */
public enum SocketLinkTypeEnum {

    /**
     *  后台
     */
    HT("ht", "后台"),
    /**
     *  app移动端
     */
    APP("app", "app移动端"),
    /**
     *  地图平台
     */
    MAP("map", "地图平台"),

    ALL("all", "全部");



    private final String value;
    private final String text;

    SocketLinkTypeEnum(String value, String text) {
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
        for (SocketLinkTypeEnum status : SocketLinkTypeEnum.values()) {
            if (status.getValue().equals(value)) {
                return status.getText();
            }
        }
        return "";
    }

    /**
     * 根据value值得到枚举值
     * @param value
     * @return
     */
    public static SocketLinkTypeEnum getEnumByValue(String value) {
        for (SocketLinkTypeEnum status : SocketLinkTypeEnum.values()) {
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
        for (SocketLinkTypeEnum status : SocketLinkTypeEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
