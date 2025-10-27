package org.jeecg.modules.thirdparty.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.thirdparty.entity.ErpOrderGoods;

@DS("multi-sqlserver-datasource")
public interface ErpOrderGoodsMapper extends BaseMapper<ErpOrderGoods> {
}
