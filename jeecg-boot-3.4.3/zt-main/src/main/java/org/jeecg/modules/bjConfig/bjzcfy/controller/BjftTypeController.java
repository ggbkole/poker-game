package org.jeecg.modules.bjConfig.bjzcfy.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.bjzcfy.entity.BjftType;
import org.jeecg.modules.system.entity.SysDict;
import org.jeecg.modules.system.entity.SysDictItem;
import org.jeecg.modules.system.service.ISysDictItemService;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Api(tags="报价组成配置")
@RestController
@RequestMapping("/bjzc/bjType")
@Slf4j
public class BjftTypeController {

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysDictItemService sysDictItemService;


    /**
     * 获取报价所有的组成
     * @return
     */
    @ApiOperation(value="报价组成配置-报价组成列表", notes="报价组成配置-报价组成列表")
    @GetMapping(value = "/list")
    public Result<?> queryList() {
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
        return  Result.OK(list);
    }

    /**
     * 编辑报价组成
     * @return
     */
    @ApiOperation(value="报价组成配置-编辑报价组成", notes="报价组成配置-编辑报价组成")
    @PostMapping (value = "/editList")
    public Result<?> editList(@RequestBody List<BjftType> list){
        if (list==null || list.size()==0){
            return Result.error("错误参数不能为空");
        }
        List<SysDictItem> sysDictItems = queryListByDict();
        Map<String, SysDictItem> dictMap = sysDictItems.stream().collect(Collectors.toMap(SysDictItem::getId, item -> item));
        for (BjftType bjftType : list) {
            SysDictItem sysDictItem = dictMap.get(bjftType.getId());
            if (sysDictItem==null){
                return Result.error("错误，存在，不存在的类型");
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
        return Result.OK();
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
}
