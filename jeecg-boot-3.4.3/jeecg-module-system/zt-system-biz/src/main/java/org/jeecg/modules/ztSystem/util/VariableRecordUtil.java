package org.jeecg.modules.ztSystem.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.api.VariableRecordApi;
import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.jeecg.modules.ztSystem.entity.SysVariableRecord;
import org.jeecg.modules.ztSystem.service.ISysVariableRecordService;
import org.jeecg.modules.ztSystem.vo.FieldConfigVo;
import org.jeecg.modules.ztSystem.vo.VariableObjVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author xue
 */
@Component
@Slf4j
public class VariableRecordUtil implements VariableRecordApi {
    @Autowired
    private ISysVariableRecordService sysVariableRecordService;

    @Autowired
    public RedisTemplate<String, Object> redisTemplate;

    private Gson gson = new Gson();

    private Map<String, VariableObjVo> map = new HashMap<>();

    @Cacheable(value = ZtCacheConstant.SYS_VARIABLE_CACHE,key = "#code")
    public <T> T  getVariableByCode(String code,Class<T> classOfT){
        log.info("无缓存variableCache的时候调用这里！");
        QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysVariableRecord::getCode,code);
        SysVariableRecord variableRecord = sysVariableRecordService.getOne(queryWrapper);
        T target = gson.fromJson(variableRecord.getJson(), classOfT);
        return target;
    }
    @Cacheable(value = ZtCacheConstant.SYS_VARIABLE_CACHE,key = "#code")
    public<T> T getVariableByCode(String code,Type typeOfT) {
        log.info("无缓存variableCache的时候调用这里！");
        QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysVariableRecord::getCode,code);
        SysVariableRecord variableRecord = sysVariableRecordService.getOne(queryWrapper);
        T target = gson.fromJson(variableRecord.getJson(), typeOfT);
        return target;
    }

    /**
     * 清除缓存
     */
    public void deleteCacheable(){
        log.info("清除VariableRecordUtil相关缓存......");
        Set keys = redisTemplate.keys(ZtCacheConstant.SYS_VARIABLE_CACHE + "*");
        redisTemplate.delete(keys);
    }


    /**
     * 添加在容器中的bean 的引用 方便更新在容器中的值
     * @param code
     * @param classOfT
     */
    public<T> T addVariableObj(String code, Class<T> classOfT){
        log.info(code+"值被加入容器中，同时加入VariableRecordUtil的map 变量中");
        T obj = this.getVariableByCode(code, classOfT);
        VariableObjVo variableObjVo = new VariableObjVo(obj,classOfT);
        map.put(code,variableObjVo);
        return obj;
    }

    /**
     * 更新在容器中的 值
     * @param variable
     */
    public void updateVariableObj(SysVariableRecord variable){
        VariableObjVo variableObjVo = map.get(variable.getCode());
        if (variableObjVo == null) {
            return;
        }
        log.info(variable.getCode()+"值被编辑，会同步更新后端在容器中的值");
        // 如果不是空
        Object oldValue = variableObjVo.getObj();
        Object newValue = gson.fromJson(variable.getJson(), variableObjVo.getTypeClass());
        BeanUtils.copyProperties(newValue, oldValue,variableObjVo.getTypeClass());
    }


}
