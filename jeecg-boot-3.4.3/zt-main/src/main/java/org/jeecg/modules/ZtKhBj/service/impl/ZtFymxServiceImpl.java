package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.mapper.ZtFymxMapper;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 零件报价费用明细
 * @Author: jeecg-boot
 * @Date:   2025-06-07
 * @Version: V1.0
 */
@Service
public class ZtFymxServiceImpl extends ServiceImpl<ZtFymxMapper, ZtFymx> implements IZtFymxService {

    /**
     * 删除历史明细
     * @param id
     */
    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtFymx> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(ZtFymx::getMainId,id);
        this.remove(deleteWrapper);
    }

    @Override
    public void removeByMainIds(List<String> ids) {
        QueryWrapper<ZtFymx> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().in(ZtFymx::getMainId,ids);
        this.remove(deleteWrapper);
    }
}
