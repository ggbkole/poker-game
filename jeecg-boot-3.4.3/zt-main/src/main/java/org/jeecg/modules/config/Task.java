package org.jeecg.modules.config;

import lombok.Getter;
import lombok.Setter;

public class Task {
    @Getter
    @Setter
    private String msgId;


    /**
     * null 代表未识别     true 代表被设置停止  false 代表已经正常识别结束
     */
    @Getter
    @Setter
    private Boolean stop = null;
}
