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
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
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
    private BjftTypeServiceImpl bjftTypeService;

    /**
     * 获取报价所有的组成
     * @return
     */
    @ApiOperation(value="报价组成配置-报价组成列表", notes="报价组成配置-报价组成列表")
    @GetMapping(value = "/list")
    public Result<?> queryList() {
        List<BjftType> list = bjftTypeService.queryList();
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
        bjftTypeService.editList(list);
        return Result.OK();
    }


}
