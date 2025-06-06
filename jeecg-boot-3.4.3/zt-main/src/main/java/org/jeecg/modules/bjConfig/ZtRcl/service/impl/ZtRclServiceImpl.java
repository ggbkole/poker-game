package org.jeecg.modules.bjConfig.ZtRcl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.ZtRcl.mapper.ZtRclMapper;
import org.jeecg.modules.bjConfig.ZtRcl.service.IZtRclService;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 热处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(2)
public class ZtRclServiceImpl extends ServiceImpl<ZtRclMapper, ZtRcl> implements IZtRclService {

    /**
     * 热处理匹配
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 热处理
        String rcl = tuzhiData.getTuZhi().getRcl();
        QueryWrapper<ZtRcl> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtRcl::getType,rcl);
        ZtRcl one = this.getOne(queryWrapper);
        if (one==null){
            return;
        }
        // 热处理
        String type = one.getType();
        item.setRcl(type);
    }
}
