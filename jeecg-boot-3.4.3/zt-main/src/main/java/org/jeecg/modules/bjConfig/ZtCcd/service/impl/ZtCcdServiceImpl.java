package org.jeecg.modules.bjConfig.ZtCcd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtCcd.entity.ZtCcd;
import org.jeecg.modules.bjConfig.ZtCcd.mapper.ZtCcdMapper;
import org.jeecg.modules.bjConfig.ZtCcd.service.IZtCcdService;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description: 粗糙度成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(3)
public class ZtCcdServiceImpl extends ServiceImpl<ZtCcdMapper, ZtCcd> implements IZtCcdService {

    /**
     * 匹配粗糙度
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 表面粗糙度
        String bmccd = tuzhiData.getTuZhi().getBmccd();
        // 提取出数字部分
        bmccd = extractNumber(bmccd);
        if (bmccd==null){
            return;
        }
        QueryWrapper<ZtCcd> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtCcd::getType,bmccd);
        ZtCcd one = this.getOne(queryWrapper);
        if (one == null){
            return;
        }
        item.setBmccd(one.getType());
    }


    /**
     * 计算粗糙度系数
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo) {
        String bmccd = item.getBmccd();
        ZtCcd ccd = null;
        if (StringUtils.isNotBlank(bmccd) ){
            QueryWrapper<ZtCcd> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(ZtCcd::getType,bmccd);
            ccd = this.getOne(queryWrapper);
        }
        bjAllDataVo.setTableData(FyTypeEnum.CCD,ccd);
    }


    private static String extractNumber(String str) {
        if (StringUtils.isBlank(str)){
            return null;
        }
        // 匹配一个或多个数字，可能包含小数点
        Pattern pattern = Pattern.compile("\\d+(\\.\\d+)?");
        Matcher matcher = pattern.matcher(str);
        if (matcher.find()) {
            double xs = Double.parseDouble(matcher.group());
            return "Ra"+xs;
        }
        return null;
    }

}
