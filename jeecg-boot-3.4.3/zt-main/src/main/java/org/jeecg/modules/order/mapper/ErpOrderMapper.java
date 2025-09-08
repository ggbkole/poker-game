package org.jeecg.modules.order.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.order.entity.ZtOrder;
import org.jeecg.modules.order.vo.ZtOrderNum;

/**
 * 数据源 是强瑞的内部系统
 */
@DS("multi-sqlserver-datasource")
public interface ErpOrderMapper extends BaseMapper<ZtOrderNum> {
}
