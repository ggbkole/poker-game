package org.jeecg.modules.enums;

/**
 * @author 13603
 */

public enum ComLinkEnum {
    /**
     * 这个是demo 后续有了一个可以删除
     */
    LAYER_ROLE("zt_layer-sys_role"),

    /**
     * 数据规则 和 角色表关联
     */
    DATA_RULE_ROLE("zt_data_rule-sys_role");


    private final String value;

    ComLinkEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


    /**
     * 检查 值是否存在
     * @param value
     * @return
     */
    public static Boolean checkValueExist(String value) {
        for (ComLinkEnum status : ComLinkEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
