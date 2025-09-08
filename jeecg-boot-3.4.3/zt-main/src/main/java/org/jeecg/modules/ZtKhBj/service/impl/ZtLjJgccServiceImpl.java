package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import org.jeecg.modules.ZtKhBj.mapper.ZtLjJgccMapper;
import org.jeecg.modules.ZtKhBj.service.IZtLjJgccService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @Description: 零件加工时长
 * @Author: jeecg-boot
 * @Date:   2025-08-31
 * @Version: V1.0
 */
@Service
public class ZtLjJgccServiceImpl extends ServiceImpl<ZtLjJgccMapper, ZtLjJgcc> implements IZtLjJgccService {


    /**
     * 根据零件主表id 获取数据
     * @param mainId
     * @return
     */
    @Override
    public List<ZtLjJgcc> getListByMainid(String mainId) {
        QueryWrapper<ZtLjJgcc> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjJgcc::getMainId,mainId);
        List<ZtLjJgcc> list = this.list(queryWrapper);
        return Optional.ofNullable(list).orElse(new ArrayList<>());
    }

    /**
     * 根据主表id 删除数据
     * @param id
     */
    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtLjJgcc> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(ZtLjJgcc::getMainId,id);
        this.remove(deleteWrapper);
    }
}
