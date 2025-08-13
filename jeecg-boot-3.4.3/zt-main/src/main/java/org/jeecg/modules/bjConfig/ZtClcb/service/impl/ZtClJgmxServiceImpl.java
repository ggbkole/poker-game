package org.jeecg.modules.bjConfig.ZtClcb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClJgmx;
import org.jeecg.modules.bjConfig.ZtClcb.mapper.ZtClJgmxMapper;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClJgmxService;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 材料价格明细
 * @Author: jeecg-boot
 * @Date:   2025-08-12
 * @Version: V1.0
 */
@Service
public class ZtClJgmxServiceImpl extends ServiceImpl<ZtClJgmxMapper, ZtClJgmx> implements IZtClJgmxService {

    /**
     * 根据主表id 删除数据
     * @param id
     */
    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtClJgmx> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(ZtClJgmx::getMainId,id);
        this.remove(deleteWrapper);
    }

    @Override
    public List<ZtClJgmx> getListByMainId(String id) {
        QueryWrapper<ZtClJgmx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtClJgmx::getMainId,id);
        return Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
    }

    /**
     * 根据主表id 获取根据主表id 分组的数据
     * @param clIdList
     * @return
     */
    @Override
    public Map<String, List<ZtClJgmx>> getMapByMainId(List<String> clIdList) {
        QueryWrapper<ZtClJgmx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtClJgmx::getMainId,clIdList);
        List<ZtClJgmx> ztClJgmxes = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
        return ztClJgmxes.stream().collect(Collectors.groupingBy(ZtClJgmx::getMainId));
    }
}
