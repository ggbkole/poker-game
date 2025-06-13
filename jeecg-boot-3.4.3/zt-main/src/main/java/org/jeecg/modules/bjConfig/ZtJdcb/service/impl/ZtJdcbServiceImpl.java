package org.jeecg.modules.bjConfig.ZtJdcb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtCcd.entity.ZtCcd;
import org.jeecg.modules.bjConfig.ZtJdcb.entity.ZtJdcb;
import org.jeecg.modules.bjConfig.ZtJdcb.mapper.ZtJdcbMapper;
import org.jeecg.modules.bjConfig.ZtJdcb.service.IZtJdcbService;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Description: 精度成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(4)
public class ZtJdcbServiceImpl extends ServiceImpl<ZtJdcbMapper, ZtJdcb> implements IZtJdcbService {

    /**
     * 匹配精度
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        Map<String, Object> jdMap = tuzhiData.getTuZhi().getJd();
        if (jdMap==null){
            return;
        }
        List<Double> list = new ArrayList<>();
        for (String key : jdMap.keySet()) {
            Object value = jdMap.get(key);
            if (!(value instanceof String)) {
                continue;
            }
            // 是字符串
            Double aDouble = parseTolerance((String)value);
            if (aDouble==null){
                continue;
            }
            //
            list.add(aDouble);
        }
        if (list.size()==0){
            return;
        }
        // list 找到最小的
        double min = Collections.min(list);
        // 查询最小的精度匹配

        QueryWrapper<ZtJdcb> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtJdcb::getType,min);
        ZtJdcb one = this.getOne(queryWrapper);
        if (one==null){
            return;
        }
        item.setJd(one.getType()+"");
    }


    /**
     * 匹配精度系数
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo) {
        String jd = item.getJd();
        ZtJdcb jdItem = null;
        if (StringUtils.isNotBlank(jd) ){
            QueryWrapper<ZtJdcb> queryWrapper =new QueryWrapper<>();
            double jdD = Double.parseDouble(jd);
            queryWrapper.lambda().eq(ZtJdcb::getType,jdD);
            jdItem = this.getOne(queryWrapper);
        }
        bjAllDataVo.setTableData(FyTypeEnum.JD,jdItem);
    }


    /**
     * 解析精度字符串为Double值（移除±符号）
     */
    private static Double parseTolerance(String tolerance) {
        try {
            return Double.parseDouble(tolerance.replace("±", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
