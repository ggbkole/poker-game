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
    private IZtLjbjService ztLjbjService;


    @Value("${zt.nginx.url}")
    private String nginxPath;

    /**
     * 分页列表查询
     *
     * @return
     */
    @ZtAutoDict
    @ApiOperation(value="查询零件报价信息-根据试制号和零件名称", notes="查询零件报价信息-根据试制号和零件名称")
    @PostMapping(value = "/queryLjbjInfo")
    public Result<?> queryLjbjInfo(@RequestBody LjbjInfoVo query) {
        /**
         * 根据试制号和零件名称 获取数据
         */
        ZtLjbj ljbj = ztLjbjService.getInfoBySzhAndLjName(query.getSzh(),query.getTitle());
        if (ljbj == null) {
            return Result.OK();
        }
        // 零件报价
        LjbjInfoVo ljbjInfoVo = new LjbjInfoVo();
        ljbjInfoVo.setNowTime(new Date());
        BeanUtils.copyProperties(ljbj,ljbjInfoVo);

        // 设置图纸
        List<String> tuList = StrCommonUtil.split(ljbj.getTuzFile());
        Optional<String> pngFileOpt = tuList.stream().filter(path -> path.toLowerCase().endsWith(".png")).findFirst();
        String imgFilePath = pngFileOpt.orElse(null);
        if (StringUtils.isNotBlank(imgFilePath)) {
            String  path = nginxPath+"/zt-bjtlnew/sys/common/static/"+imgFilePath;
            ljbjInfoVo.setImg(path);
        }

        // 分钟
        double jgTime = ChatVoFactoryUtil.roundHalfUpDecimals(ljbj.getJgTime() / 60.0,2);
        ljbjInfoVo.setJgTime(jgTime);
        ljbjInfoVo.setDj(ljbj.getZzJg());

        List<ZtFymx> fymxList = Optional.ofNullable(ljbj.getFymxList()).orElse(new ArrayList<>()) ;
        List<LjbjInfoVo.Fymx> fyList = new ArrayList<>();
        // 机加费用
        Double jjFy = 0.0;
        for (ZtFymx ztFymx : fymxList) {
            LjbjInfoVo.Fymx item = new LjbjInfoVo.Fymx();
            item.setName(ztFymx.getName());
            Double dj = ChatVoFactoryUtil.roundHalfUpDecimals(ztFymx.getFy() / ljbj.getNum(),2);
            item.setDj(dj);
            fyList.add(item);

            if (FyTypeEnum.JJF.getValue().equals(ztFymx.getType())){
                jjFy = dj;
            }
        }
        List<ZtLjJgcc> ljJgccList = Optional.ofNullable(ljbj.getLjJgccList()).orElse(new ArrayList<>());
        List<LjbjInfoVo.LjJc> ljJcList = new ArrayList<>();
        for (ZtLjJgcc jgcc : ljJgccList) {
            LjbjInfoVo.LjJc item = new LjbjInfoVo.LjJc();
            item.setName(jgcc.getName());
            // 加工时长
            double jcJgTime = ChatVoFactoryUtil.roundHalfUpDecimals(jgcc.getJgTime() / 60.0,2);
            item.setJgTime(jcJgTime);
            // 加工费用 单价
            item.setMoney(jjFy*jgcc.getScZb());
            ljJcList.add(item);
        }

        ljbjInfoVo.setFymxList(fyList);
        ljbjInfoVo.setLjJcList(ljJcList);
        return Result.OK(ljbjInfoVo);
    }


}
