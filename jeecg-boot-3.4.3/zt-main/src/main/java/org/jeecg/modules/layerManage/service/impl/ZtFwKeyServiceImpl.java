package org.jeecg.modules.layerManage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.layerManage.entity.ZtFwKey;
import org.jeecg.modules.layerManage.entity.ZtFwLayer;
import org.jeecg.modules.layerManage.mapper.ZtFwKeyMapper;
import org.jeecg.modules.layerManage.service.IZtFwKeyService;
import org.jeecg.modules.layerManage.service.IZtFwLayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.security.SecureRandom;
import java.util.Date;

/**
 * @Description: 图层服务key
 * @Author: jeecg-boot
 * @Date:   2025-04-29
 * @Version: V1.0
 */
@Service
public class ZtFwKeyServiceImpl extends ServiceImpl<ZtFwKeyMapper, ZtFwKey> implements IZtFwKeyService {

    @Autowired
    private IZtFwLayerService ztFwLayerService;

    @Override
    public ZtFwKey checkKeyAndLayerId(String key, String layerId) {
        if (StringUtils.isBlank(key) || StringUtils.isBlank(layerId)){
            throw new  JeecgBootException("key不能为空或地址错误");
        }
        // 查询key 是否有效
        QueryWrapper<ZtFwKey> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtFwKey::getMapKey,key);
        ZtFwKey one = this.getOne(queryWrapper);
        if (one==null){
            throw new  JeecgBootException("key非法无效");
        }

        String userName = one.getUserName();
        QueryWrapper<ZtFwLayer> layerWrapper = new QueryWrapper<>();
        layerWrapper.lambda().eq(ZtFwLayer::getUserName,userName).eq(ZtFwLayer::getLayerId,layerId);
        ZtFwLayer fwLayer = ztFwLayerService.getOne(layerWrapper);

        if (fwLayer==null){
            throw new  JeecgBootException("key非法");
        }


        // 当前时间超过了失效的时间 直接报失效
        Date sxTime = one.getSxTime();
        if (new Date().after(sxTime)){
            throw new  JeecgBootException("key失效");
        }
        if (one.getAvailableNum()<=0){
            throw new  JeecgBootException("key余量不足");
        }

        return one;
    }
}
