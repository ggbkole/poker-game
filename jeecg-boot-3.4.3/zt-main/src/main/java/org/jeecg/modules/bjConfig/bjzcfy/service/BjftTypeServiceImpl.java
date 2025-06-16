package org.jeecg.modules.bjConfig.bjzcfy.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.bjConfig.bjzcfy.entity.BjftType;
import org.jeecg.modules.system.entity.SysDict;
import org.jeecg.modules.system.entity.SysDictItem;
import org.jeecg.modules.system.service.ISysDictItemService;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Service
public class BjftTypeServiceImpl {
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    /**
     * 缓存
     */
    private static List<BjftType> bjftTypeList = null;


    public List<BjftType> getList(){
        if (bjftTypeList==null){
            bjftTypeList = this.queryList();
        }
        return bjftTypeList;
    }


    /**
     * 获取
     * @return
     */
    public List<BjftType> queryList() {
        List<SysDictItem> sysDictItems = queryListByDict();
        List<BjftType> list = new ArrayList<>();
        for (SysDictItem sysDictItem : sysDictItems) {
            BjftType bjftType = new BjftType();
            bjftType.setId(sysDictItem.getId());
            bjftType.setType(sysDictItem.getItemValue());
            bjftType.setName(sysDictItem.getItemText());

            String dataJson = sysDictItem.getDataJson();
            if (StringUtils.isBlank(dataJson)){
                bjftType.setOpen(true);
            }else {
                JSONObject jsonObject = JSONObject.parseObject(dataJson);
                Boolean isJs = (Boolean)jsonObject.get("isJs");
                bjftType.setOpen(isJs);
            }

            list.add(bjftType);
        }
        return list;
    }

    /**
     * 获取报价类型字典列表
     * @return
     */
    private List<SysDictItem> queryListByDict(){
        QueryWrapper<SysDict> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(SysDict::getDictCode,"fyType");
        SysDict one = sysDictService.getOne(queryWrapper);
        if (one==null){
            return new ArrayList<>();
        }
        // 匹配数据
        List<SysDictItem> sysDictItems = Optional.ofNullable(sysDictItemService.selectItemsByMainId(one.getId())).orElse(new ArrayList<>()) ;
        return sysDictItems;
    }

    /**
     * 编辑
     * @param list
     */
    public void editList(List<BjftType> list) {
        List<SysDictItem> sysDictItems = queryListByDict();
        Map<String, SysDictItem> dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getId, item -> item));
        for (BjftType bjftType : list) {
            SysDictItem sysDictItem = dictMap.get(bjftType.getId());
            if (sysDictItem==null){
                throw new JeecgBootException("参数错误！");
            }
        }
        //  {"isJs":true}
        List<SysDictItem> sysDictItemList = new ArrayList<>();
        for (BjftType bjftType : list) {
            SysDictItem sysDictItem = dictMap.get(bjftType.getId());
            Map<String, Object> map = new HashMap<>();
            map.put("isJs",bjftType.getOpen());
            String jsonString = JSONObject.toJSONString(map);
            sysDictItem.setDataJson(jsonString);
            sysDictItemList.add(sysDictItem);
        }
        sysDictItemService.updateBatchById(sysDictItemList);

        // 更新数据
        BjftTypeServiceImpl.bjftTypeList = this.queryList();
    }

    /**
     * 检查某个报价组成是否开启
     * @param clf
     * @return
     */
    public Boolean check(FyTypeEnum clf) {
        List<BjftType> list = this.getList();
        for (BjftType bjftType : list) {
            boolean equals = clf.getValue().equals(bjftType.getType());
            if (equals){
                return bjftType.getOpen();
            }
        }
        return false;
    }
}
