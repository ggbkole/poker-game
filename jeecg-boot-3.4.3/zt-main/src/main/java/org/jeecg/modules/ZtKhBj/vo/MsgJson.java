package org.jeecg.modules.ZtKhBj.vo;

import lombok.Data;

/**
 * 消息json
 * @author 13603
 */
@Data
public class MsgJson {
    // 是否成功
    private Boolean success;
    /**
     * 消息
     */
    private String msg;

    /**
     * 消息id
     */
    private String msgId;

    /**
     * 1 识别中  5 识别完成
     */
    private Integer state;

}
