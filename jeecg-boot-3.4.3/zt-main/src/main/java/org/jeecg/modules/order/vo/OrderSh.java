package org.jeecg.modules.order.vo;


import lombok.Data;

/**
 * 订单审核
 */
@Data
public class OrderSh {
    /**
     * 订单id
     */
    private String orderId;

    /**
     * 审核的type  OrderShTypeEnums 枚举的值
     */
    private String shType;

    /**
     * 审核 0不通过 1通过
     */
    private String  state;

    /**
     * 备注
     */
    private String bz;

}
