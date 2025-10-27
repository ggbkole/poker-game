package org.jeecg.modules.thirdparty.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.thirdparty.entity.QrCodeView;

/**
 * 一码通 二维码对应的视图信息
 */
@DS("multi-sqlserver-datasource")
public interface ErpQrCodeViewMapper extends BaseMapper<QrCodeView> {
}