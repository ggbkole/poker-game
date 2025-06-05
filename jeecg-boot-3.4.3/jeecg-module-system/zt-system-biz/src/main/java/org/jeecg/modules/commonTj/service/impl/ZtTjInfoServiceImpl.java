package org.jeecg.modules.commonTj.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.commonTj.entity.ZtTjInfo;
import org.jeecg.modules.commonTj.mapper.ZtTjInfoMapper;
import org.jeecg.modules.commonTj.service.IZtTjInfoService;
import org.jeecg.modules.commonTj.vo.TjVo;
import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;
import org.jeecg.modules.util.StrCommonUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Description: 全局统计条件记录表
 * @Author: jeecg-boot
 * @Date:   2024-12-25
 * @Version: V1.0
 */
@Service
public class ZtTjInfoServiceImpl extends ServiceImpl<ZtTjInfoMapper, ZtTjInfo> implements IZtTjInfoService {

    @Override
    public List<ZtTjInfoVo> transform(List<ZtTjInfo> records) {
        records = Optional.ofNullable(records).orElse(new ArrayList<>());
        List<ZtTjInfoVo> list= new ArrayList<>();
        for (ZtTjInfo record : records) {
            ZtTjInfoVo transform = this.transform(record);
            list.add(transform);
        }
        return  list;
    }

    @Override
    public ZtTjInfoVo transform(ZtTjInfo record) {
        ZtTjInfoVo item = new ZtTjInfoVo();
        BeanUtils.copyProperties(record,item);
        String json = record.getJson();
        List<TjVo> tjVoList = JSONObject.parseArray(json, TjVo.class);
        item.setTjVoList(tjVoList);

        String paramArr = record.getParamArr();
        List<ZtTjInfoVo.ParamOne> paramOneList = JSONObject.parseArray(paramArr, ZtTjInfoVo.ParamOne.class);
        item.setParamList(paramOneList);
        return item;
    }

    @Override
    public List<ZtTjInfoVo> getByCodes(List<String> codes) {
        if (codes==null || codes.size()==0){
            return new ArrayList<>();
        }
        QueryWrapper<ZtTjInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtTjInfo::getCode,codes);
        List<ZtTjInfo> list = this.list(queryWrapper);
        return this.transform(list);
    }

    @Override
    public ZtTjInfoVo getByCode(String code) {
        QueryWrapper<ZtTjInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtTjInfo::getCode,code);
        ZtTjInfo one = this.getOne(queryWrapper);
        if (one==null){
            return null;
        }
        return this.transform(one);
    }
}
