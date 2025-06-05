package org.jeecg.modules.ztSystem.enums;

/**
 * SysTagTag hasChild 类型枚举
 * @author 13603
 */
public enum TreeTagTypeEnum {
    /**
     * 菜单类型
     */
    LEAF("0", "叶子类型",false),
    MENU("1", "菜单节点",false),
    BUTTON("2","按钮类型",true);



    // 值
    private final String value;
    // 描述
    private final String text;
    // 是否过滤
    private final boolean filter;

    TreeTagTypeEnum(String value, String text, boolean filter) {
        this.value = value;
        this.text = text;
        this.filter = filter;
    }

    public String getValue() {
        return value;
    }

    public String getText() {
        return text;
    }

    /**
     * 根据value 获取枚举
     * @param value
     * @return
     */
    public static TreeTagTypeEnum getTextByValue(String value) {
        for (TreeTagTypeEnum status : TreeTagTypeEnum.values()) {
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
        for (TreeTagTypeEnum status : TreeTagTypeEnum.values()) {
            if (status.getValue() == value) {
                return true;
            }
        }
        return false;
    }
}
