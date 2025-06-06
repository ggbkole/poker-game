package org.jeecg.modules.bjConfig.ZtClcb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtClcb.mapper.ZtClcbMapper;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClcbService;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 材料成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(1)
public class ZtClcbServiceImpl extends ServiceImpl<ZtClcbMapper, ZtClcb> implements IZtClcbService{

    /**
     * 匹配材料成本 需要设置 材料 和密度
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 匹配材料
        String cl = tuzhiData.getTuZhi().getMat();
        QueryWrapper<ZtClcb> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtClcb::getCzmc,cl);
        ZtClcb clItem = this.getOne(queryWrapper);
        if (clItem==null){
            return;
        }
        item.setCl(clItem.getCzmc());
        item.setClMd(clItem.getMd());
    }

    @Override
    public String getCzlxByczmc(String clName) {
        QueryWrapper<ZtClcb> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtClcb::getCzmc,clName);
        ZtClcb clItem = this.getOne(queryWrapper);
        if (clItem==null){
            return null;
        }
        return clItem.getCzlx();
    }
}
