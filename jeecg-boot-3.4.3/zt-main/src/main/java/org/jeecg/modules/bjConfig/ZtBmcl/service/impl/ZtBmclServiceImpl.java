package org.jeecg.modules.bjConfig.ZtBmcl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import org.jeecg.modules.bjConfig.ZtBmcl.mapper.ZtBmclMapper;
import org.jeecg.modules.bjConfig.ZtBmcl.service.IZtBmclService;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 表面处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(6)
public class ZtBmclServiceImpl extends ServiceImpl<ZtBmclMapper, ZtBmcl> implements IZtBmclService {

    /**
     * 表面处理类型
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 获取表面处理类型
        String finish = tuzhiData.getTuZhi().getFinish();
        QueryWrapper<ZtBmcl> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtBmcl::getName,finish);
        ZtBmcl one = this.getOne(queryWrapper);
        if (one==null){
            return;
        }
        // 设置匹配到的表面处理类型
        item.setBmcl(one.getName());
    }
}
