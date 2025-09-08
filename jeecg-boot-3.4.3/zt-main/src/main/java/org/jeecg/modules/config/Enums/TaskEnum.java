package org.jeecg.modules.config.Enums;

import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;

import java.util.Objects;

public enum TaskEnum {

    /**
     * 转态流程制 前端
     *          1: '识别中',
     *         2: '等待识别',
     *         3: '上传中',
     *         4: '等待上传',
     *         5: '识别完成',
     */
    SBZ(1, "识别中"),
    DDSB(2, "等待识别"),
    SBWC(5, "识别完成");

    private final Integer value;
    private final String text;

    TaskEnum(Integer value, String text) {
        this.value = value;
        this.text = text;
    }

    public Integer getValue() {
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
    public static String getTextByValue(Integer value) {
        for (TaskEnum status : TaskEnum.values()) {
            if (status.getValue().equals(value)) {
                return status.getText();
            }
        }
        return "";
    }


    public static TaskEnum getFyTypeEnumByValue(Integer value) {
        for (TaskEnum status : TaskEnum.values()) {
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
    public static Boolean checkValueExist(Integer value) {
        for (TaskEnum status : TaskEnum.values()) {
            if (Objects.equals(status.getValue(), value)) {
                return true;
            }
        }
        return false;
    }

}
