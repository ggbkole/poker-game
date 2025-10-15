package org.jeecg.modules.external.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.external.service.ExternalService;
import org.jeecg.modules.external.vo.LibjYmt;
import org.jeecg.modules.external.vo.LibjYmtInfoVo;
import org.jeecg.modules.external.vo.LjbjInfoVo;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Api(tags="外部调用api查询")
@RestController
@RequestMapping("/external/api")
@Slf4j
public class ExternalController {




    @Autowired
    private ExternalService externalService;


    /**
     * 分页列表查询
     *
     * @return
     */
    @ZtAutoDict
    @ApiOperation(value="查询零件报价信息-根据试制号和零件名称", notes="查询零件报价信息-根据试制号和零件名称")
    @PostMapping(value = "/queryLjbjInfo")
    public Result<?> queryLjbjInfo(@RequestBody LjbjInfoVo query) {
        LjbjInfoVo ljbjInfoVo = externalService.queryLjbjInfo(query);
        return Result.OK(ljbjInfoVo);
    }

    /**
     * 分页列表查询
     *
     * @return
     */
    @ZtAutoDict
    @ApiOperation(value="查询零件报价信息-根据一码通查询价格", notes="查询零件报价信息-根据一码通查询价格")
    @PostMapping(value = "/queryInfoByYmt")
    public Result<?> queryInfoByYmt(@RequestBody LibjYmt query) {
        LibjYmtInfoVo item = externalService.queryInfoByYmt(query);
        return Result.OK(item);
    }


}
