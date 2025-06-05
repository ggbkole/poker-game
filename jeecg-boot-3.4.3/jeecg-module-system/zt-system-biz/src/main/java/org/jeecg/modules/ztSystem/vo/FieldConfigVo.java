package org.jeecg.modules.ztSystem.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 13603
 */
@Data
public class FieldConfigVo {
    private List<Menu> menu = new ArrayList<>();
    private List<Menu> leaf = new ArrayList<>();

    @Data
    public static class Menu{
        private String zName;
        private String yName;
        private String type;
        private String component;
        private String componentPara;
        private Boolean editable;
        private Boolean hasTargetId;


        public Menu() {
        }
    }

}
