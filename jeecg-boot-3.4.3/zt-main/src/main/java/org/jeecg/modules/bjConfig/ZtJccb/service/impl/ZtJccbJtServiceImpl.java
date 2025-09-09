package org.jeecg.modules.bjConfig.ZtJccb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccbJt;
import org.jeecg.modules.bjConfig.ZtJccb.mapper.ZtJccbJtMapper;
import org.jeecg.modules.bjConfig.ZtJccb.service.IZtJccbJtService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 机床成本阶梯
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class ZtJccbJtServiceImpl extends ServiceImpl<ZtJccbJtMapper, ZtJccbJt> implements IZtJccbJtService {

    /**
     * 根据主表id 删除数据
     * @param mainId
     */
    @Override
    public void removeByMainId(String mainId) {
        QueryWrapper<ZtJccbJt> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtJccbJt::getMainId, mainId);
        this.remove(queryWrapper);
    }

    /***
     * 根据主表ids 删除数据
     * @param mainIds
     */
    @Override
    public void removeByMainIds(List<String> mainIds) {
        QueryWrapper<ZtJccbJt> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtJccbJt::getMainId, mainIds);
        this.remove(queryWrapper);
    }

    /**
     * 根据主ids 查询分组map
     * @param mainIds
     * @return
     */
    @Override
    public Map<String, List<ZtJccbJt>> getMapList(List<String> mainIds) {
        QueryWrapper<ZtJccbJt> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtJccbJt::getMainId, mainIds);
        List<ZtJccbJt> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
        return list.stream().collect(Collectors.groupingBy(ZtJccbJt::getMainId));
    }

    /**
     * 根据主表id 查询列表
     * @param mainId
     * @return
     */
    @Override
    public List<ZtJccbJt> listbyMainId(String mainId) {
        QueryWrapper<ZtJccbJt> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtJccbJt::getMainId, mainId);
        return this.list(queryWrapper);
    }
}
