package org.jeecg.modules.order.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lombok.Data;
import org.jeecg.modules.order.vo.QrCodeView;

/**
 * 一码通 二维码对应的视图信息
 */
@DS("multi-sqlserver-datasource")
public interface ErpQrCodeViewMapper extends BaseMapper<QrCodeView> {
}