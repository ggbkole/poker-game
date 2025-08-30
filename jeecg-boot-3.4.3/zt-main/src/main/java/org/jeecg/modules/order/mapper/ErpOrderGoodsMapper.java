package org.jeecg.modules.order.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.order.vo.ErpOrderGoods;

@DS("multi-sqlserver-datasource")
public interface ErpOrderGoodsMapper extends BaseMapper<ErpOrderGoods> {
}
