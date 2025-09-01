package org.jeecg.modules.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.order.Enums.OrderShTypeEnums;
import org.jeecg.modules.order.entity.ZtOrderShMsg;
import org.jeecg.modules.order.mapper.ZtOrderShMsgMapper;
import org.jeecg.modules.order.service.IZtOrderShMsgService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 订单审核信息表
 * @Author: jeecg-boot
 * @Date:   2025-08-28
 * @Version: V1.0
 */
@Service
public class ZtOrderShMsgServiceImpl extends ServiceImpl<ZtOrderShMsgMapper, ZtOrderShMsg> implements IZtOrderShMsgService {

    /**
     * 增加一个审核的信息
     * @param orderShTypeEnums
     * @param orderId
     */
    @Override
    public void addSh(OrderShTypeEnums orderShTypeEnums, String orderId,String expand) {
        ZtOrderShMsg item = new ZtOrderShMsg();
        item.setOrderId(orderId);
        item.setType(orderShTypeEnums.getValue());
        item.setExpand(expand);
        this.save(item);
    }

    /**
     * 根据主表id 获取创建时间最新的那一条数据
     * @param orderId
     * @return
     */
    @Override
    public ZtOrderShMsg getNowDateMsgbyOrderId(String orderId) {
        QueryWrapper<ZtOrderShMsg> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtOrderShMsg::getOrderId, orderId).orderByDesc(ZtOrderShMsg::getCreateTime).last("LIMIT 1");
        return this.getOne(queryWrapper);
    }
}
