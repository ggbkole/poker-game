package org.jeecg.modules.order.service;

import org.jeecg.modules.order.Enums.OrderShTypeEnums;
import org.jeecg.modules.order.entity.ZtOrderShMsg;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 订单审核信息表
 * @Author: jeecg-boot
 * @Date:   2025-08-28
 * @Version: V1.0
 */
public interface IZtOrderShMsgService extends IService<ZtOrderShMsg> {

    /**
     * 增加一个审核 的审核信息
     * @param orderShTypeEnums
     * @param orderId
     */
    void addSh(OrderShTypeEnums orderShTypeEnums, String orderId,String expand);

    /**
     * 主表id 获取创建时间最新的数据
     * @param orderId
     * @return
     */
    ZtOrderShMsg getNowDateMsgbyOrderId(String orderId);
}
