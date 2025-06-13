package org.jeecg.modules.bjConfig.bjzcfy.entity;

import lombok.Data;

/**
 * 报价费用类型
 * @author 13603
 */
@Data
public class BjftType {
    // 数据id
    private String id;

    // 费用的类型
    private String type;

    /**
     * 名称
     */
    private String name;

    /**
     * 是否开启（开启代表该费用计入报价）
     */
    private Boolean open;
}
