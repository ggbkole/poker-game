package org.jeecg.modules.commonTj.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.commonTj.enums.FormatEnum;
import org.jeecg.modules.commonTj.enums.OperateEnum;
import org.jeecg.modules.commonTj.service.IZtTjInfoService;
import org.jeecg.modules.commonTj.service.ZtCommonTjService;
import org.jeecg.modules.commonTj.vo.TjVo;

import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Api(tags="公共统计的接口")
@RestController
@RequestMapping("/commonTj")
@Slf4j
public class CommonTjController {

    @Autowired
    private ZtCommonTjService commonTjService;

    @Autowired
    private IZtTjInfoService ztTjInfoService;

    /**
     * 获取统计的操作信息
     * @param
     * @return
     */
    @ApiOperation(value = "获取统计的操作信息", notes = "获取统计的操作信息")
    @GetMapping(value = "/getOperateInfo")
    public Result<?> getOperateInfo(){
        Map<String,Object> map = new HashMap<>();
        List<DictModel> operateTypeList = new ArrayList<>();
        List<DictModel> groupFormatList = new ArrayList<>();
        for (OperateEnum item : OperateEnum.values()) {
            DictModel dictModel = new DictModel(item.getValue(),item.getText());
            operateTypeList.add(dictModel);
        }
        for (FormatEnum item : FormatEnum.values()) {
            DictModel dictModel = new DictModel(item.getValue(),item.getText());
            groupFormatList.add(dictModel);
        }
        // 获取所有的表名
        List<DictModel> tableList = commonTjService.getAllTable();
        map.put("tableList",tableList);
        map.put("operateTypeList",operateTypeList);
        map.put("groupFormatList",groupFormatList);
        return Result.OK(map);
    }

    /**
     * 获取表字段信息
     * @param tableName
     * @return
     */
    @ApiOperation(value = "获取表字段信息", notes = "获取表字段信息")
    @GetMapping(value = "/getTableInfo")
    public Result<?> getTableInfo( @RequestParam(name = "tableName", required = true) String tableName){
        List<Map<String, Object>> tableInfoList = commonTjService.getTableInfoList(tableName);
        return Result.OK(tableInfoList);
    }




    /**
     * 单个统计项
     * @param item
     * @return
     */
    @ApiOperation(value = "单个统计项", notes = "单个统计项")
    @PostMapping(value = "/getTjItem")
    public Result<?> getGroupBy(@RequestBody TjVo item){
        return Result.OK(commonTjService.get(item));
    }


    /**
     * 多个统计项
     * @param list
     * @return
     */
    @ApiOperation(value = "多个统计项", notes = "多个统计项")
    @PostMapping(value = "/getTjList")
    public Result<?> getGroupBy(@RequestBody List<TjVo> list){
        Map<String,Object> allMap = commonTjService.get(list);
        return Result.OK(allMap);
    }

}
