package org.jeecg.modules.ztSystem.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.RestUtil;
import org.jeecg.modules.ztSystem.entity.ZtCnCalendar;
import org.jeecg.modules.ztSystem.mapper.ZtCnCalendarMapper;
import org.jeecg.modules.ztSystem.service.IZtCnCalendarService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;

/**
 * @Description: 中国日历表
 * @Author: jeecg-boot
 * @Date:   2024-10-10
 * @Version: V1.0
 */
@Service
@Slf4j
public class ZtCnCalendarServiceImpl extends ServiceImpl<ZtCnCalendarMapper, ZtCnCalendar> implements IZtCnCalendarService {

    /**
     * 节假日文档地址https://oneapi.coderbox.cn/doc/949712861251586
     */
    private String url="https://oneapi.coderbox.cn/openapi/public/holiday?queryType=2&date=";


    /**
     * 获取某一年的所有日期数据
     * @param currentYear
     * @return
     */
    @Override
    public List<ZtCnCalendar> getListByYear(int currentYear) {
        QueryWrapper<ZtCnCalendar> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtCnCalendar::getYear,currentYear);
        List<ZtCnCalendar> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>()) ;
        return list;
    }
    /**
     * 获取某一年的数据 如果没有 或者没有全年数据 自动获取api接口数据补充到本地并返回
     * @param currentYear
     * @return
     */
    @Override
    public List<ZtCnCalendar> getOnlineListByYear(int currentYear) {
        log.info("启动获取{}年假期补班数据",currentYear);
        List<ZtCnCalendar> listByYear = this.getListByYear(currentYear);
        if (listByYear.size()>=365){
            return listByYear;
        }
        QueryWrapper<ZtCnCalendar> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(ZtCnCalendar::getYear,currentYear);
        this.remove(deleteWrapper);
        // 否则没有365天 或者没有 就拉取远程数据
        JSONObject jsonObject = RestUtil.get(url + currentYear);
        List<Map<String,Object>> dataArr = (List)jsonObject.get("data");
        List<ZtCnCalendar> addList = new ArrayList<>();
        // 设置别名，用于对应bean的字段名
        HashMap<String, String> mapping = new HashMap<>();
        mapping.put("date","dayDate");
        for (Map<String,Object> item : dataArr) {
            item.put("year",currentYear);
            ZtCnCalendar ztCnCalendar = BeanUtil.toBean(item, ZtCnCalendar.class, CopyOptions.create().setFieldMapping(mapping));
            addList.add(ztCnCalendar);
        }
        if (addList.size()<=0){
            throw new JeecgBootException("错误！无"+currentYear+"年的假期日历数据");
        }
        this.saveBatch(addList);
        return addList;
    }
}
