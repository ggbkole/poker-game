package org.jeecg.modules.ZtKhBj.Enums;

/**
 * 费用枚举
 * @author 13603
 */

public enum FyTypeEnum {
    /**
     *
     */
    CLF("clf", "材料费"),
    RCLF("rclf", "热处理费"),
    JJF("jjf", "机加费"),
    BCF("bcf", "表处费"),
    RGF("rgf", "人工费"),
    QTF("qtf", "其他费"),
    GLLRF("gllrf", "管理&利润费"),

    JD("jd","精度系数"),
    CCD("ccd","粗糙度系数");

    private final String value;
    private final String text;

    FyTypeEnum(String value, String text) {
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
        for (FyTypeEnum status : FyTypeEnum.values()) {
            if (status.getValue().equals(value)) {
                return status.getText();
            }
        }
        return "";
    }


    public static FyTypeEnum getFyTypeEnumByValue(String value) {
        for (FyTypeEnum status : FyTypeEnum.values()) {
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
        for (FyTypeEnum status : FyTypeEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
