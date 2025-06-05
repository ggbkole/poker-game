package org.jeecg.modules.layerManage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.CacheConstant;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.entity.ZtUserLayer;
import org.jeecg.modules.layerManage.mapper.ZtUserLayerMapper;
import org.jeecg.modules.layerManage.service.IZtUserLayerService;
import org.jeecg.modules.monitor.service.RedisService;
import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 用户图层表
 * @Author: jeecg-boot
 * @Date:   2023-09-25
 * @Version: V1.0
 */
@Service
@Slf4j
public class ZtUserLayerServiceImpl extends ServiceImpl<ZtUserLayerMapper, ZtUserLayer> implements IZtUserLayerService {
    @Autowired
    private ZtUserLayerMapper ztUserLayerMapper;

    @Autowired
    RedisUtil redisUtil;

    @Autowired
    public RedisTemplate redisTemplate;
    @Autowired
    @Lazy
    private IZtUserLayerService that;

    @Override
    @Cacheable(value = ZtCacheConstant.USER_LAYER_ALL_CACHE)
    public Map<String,ZtUserLayer> mapAll() {
        log.info("无缓存USER_LAYER_CACHE的时候调用这里！");
        List<ZtUserLayer> userLayers = ztUserLayerMapper.getUserLayers();
        List<ZtUserLayer> list = Optional.ofNullable(userLayers).orElse(new ArrayList<>());
        Map<String, ZtUserLayer> collect = list.stream().collect(Collectors.toMap(ZtUserLayer::getId, item -> item));
        return collect;
    }

    public ZtUserLayer getUserLayerById(String id) {
        String keyStr = ZtCacheConstant.USER_LAYER_CACHE + "::" + id;
        Boolean bool = redisUtil.hasKey(keyStr);
        if (bool){
            return (ZtUserLayer)redisUtil.get(keyStr);
        }else {
            return null;
        }
    }

    @Override
    public ZtUserLayer getCacheById(String id) {
        String keyStr = ZtCacheConstant.USER_LAYER_CACHE + "::" + id;
        Boolean bool = redisUtil.hasKey(keyStr);
        ZtUserLayer item =null;
        try {
            if (bool){
                item = (ZtUserLayer)redisUtil.get(keyStr);
            }else {
                item = that.mapAll().get(id);
                if (item==null){
                    return null;
                }
            }
        }catch (Exception e) {
            log.error("缓存转化失败");
            return null;
        }
        int residueNum = item.getResidueNum()-1;
        item.setResidueNum( residueNum <0 ? -1 : residueNum);
        if (item.getResidueNum()%100 == 0){
            ztUserLayerMapper.updateById(item);
        }

        redisUtil.set(keyStr, item);
        return item;
    }

    /**
     * 更新所有缓存的 数据库中
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllCache(){
        Set<String> keys = redisTemplate.keys(ZtCacheConstant.USER_LAYER_CACHE + "*");
        for (String key : keys) {
            try {
                ZtUserLayer item = (ZtUserLayer)redisUtil.get(key);
                ztUserLayerMapper.updateById(item);
            }catch (Exception e) {
                log.error("缓存更新失败",e);
            }

        }
    }

    /**
     * 删除相关缓存
     */
    public void deleteAllCache() {
        that.updateAllCache();
        Set keys = redisTemplate.keys(ZtCacheConstant.USER_LAYER_CACHE + "*");
        Set keys2 = redisTemplate.keys(ZtCacheConstant.USER_LAYER_ALL_CACHE + "*");
        redisTemplate.delete(keys);
        redisTemplate.delete(keys2);
    }


    /**
     * 重置剩余次数
     */
    public void resetResidueNum(){
        // 重置数据库的数据
        ztUserLayerMapper.resetResidueNum();
        // 删除在redis的缓存
        Set keys = redisTemplate.keys(ZtCacheConstant.USER_LAYER_CACHE + "*");
        Set keys2 = redisTemplate.keys(ZtCacheConstant.USER_LAYER_ALL_CACHE + "*");
        redisTemplate.delete(keys);
        redisTemplate.delete(keys2);
    }

}
