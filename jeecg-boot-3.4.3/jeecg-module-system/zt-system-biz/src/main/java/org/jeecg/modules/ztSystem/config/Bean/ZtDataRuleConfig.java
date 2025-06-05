package org.jeecg.modules.ztSystem.config.Bean;

import lombok.Data;

import java.util.List;

/**
 * 记录 数据接口开关的实体类
 * @author 13603
 */
@Data
public class ZtDataRuleConfig {
    /**
     * 数据规则列表
     */
    private List<DataRule> dataRuleList;

    /**
     * 固定授权按钮列表
     */
    private List<Button> buttonList;


    /**
     *根据code 获取 一个Button
     * @param code
     * @return
     */
    public Button getButtonByCode(String code){
        for (Button button : buttonList) {
            if (button.getCode().equals(code)){
                return button;
            }
        }
        return null;
    }

    /**
     * 固定授权的按钮列表
     */
    @Data
    public static class DataRule{
        private String classMethod;
        private boolean open;
        public DataRule() {
        }
    }

    @Data
    public static class Button{
        /**
         * 按钮名称
         */
        private String name;
        /**
         *  按钮编码
         */
        private String code;
        // 是否打开
        private boolean open;
        public Button() {
        }
    }


}
