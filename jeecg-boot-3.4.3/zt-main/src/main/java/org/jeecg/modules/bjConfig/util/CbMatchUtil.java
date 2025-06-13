package org.jeecg.modules.bjConfig.util;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.bjConfig.bjzcfy.entity.BjftType;
import org.jeecg.modules.system.entity.SysDict;
import org.jeecg.modules.system.entity.SysDictItem;
import org.jeecg.modules.system.service.ISysDictItemService;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 成本匹配工具
 * @author 13603
 */
@Component
public class CbMatchUtil {

    @Autowired
    private Map<String,CbMatchInterface> cbMatchMap;


    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    /**
     * 获取排序的处理
     * @return
     */
    public List<CbMatchInterface> getSortedByCustomPriority() {
        List<CbMatchInterface> implementations = new ArrayList<>(cbMatchMap.values());
        implementations.sort((impl1, impl2) -> {
            MatchPriority p1 = AopUtils.getTargetClass(impl1).getAnnotation(MatchPriority.class);
            MatchPriority p2 = AopUtils.getTargetClass(impl2).getAnnotation(MatchPriority.class);
            int priority1 = p1 != null ? p1.value() : 0;
            int priority2 = p2 != null ? p2.value() : 0;
            return Integer.compare(priority1, priority2);
        });
        return implementations;
    }

    /**
     * 获取报价费用的组成的config
     * @return
     */
    public Map<FyTypeEnum, Boolean>  getBjfyMapConfig(){
        Map<FyTypeEnum, Boolean> bjfyMapConfig = new HashMap<>();
        for (FyTypeEnum value : FyTypeEnum.values()) {
            bjfyMapConfig.put(value,true);
        }
        QueryWrapper<SysDict> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(SysDict::getDictCode,"fyType");
        SysDict one = sysDictService.getOne(queryWrapper);
        if (one==null){
            return bjfyMapConfig;
        }
        // 匹配数据
        List<SysDictItem> sysDictItems = Optional.ofNullable(sysDictItemService.selectItemsByMainId(one.getId())).orElse(new ArrayList<>()) ;
        for (SysDictItem sysDictItem : sysDictItems) {
            FyTypeEnum fyTypeEnum = FyTypeEnum.getFyTypeEnumByValue(sysDictItem.getItemValue());
            if (fyTypeEnum==null){
                continue;
            }
            String dataJson = sysDictItem.getDataJson();
            if (StringUtils.isBlank(dataJson)){
                continue;
            }
            JSONObject jsonObject = JSONObject.parseObject(dataJson);
            // {"isJs":true}
            Boolean isJs = (Boolean)jsonObject.get("isJs");
            bjfyMapConfig.put(fyTypeEnum,isJs);
        }
        return bjfyMapConfig;
    }

}
