package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.annotation.TableField;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.mapper.ZtKhBjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
public class ZtKhBjServiceImpl extends ServiceImpl<ZtKhBjMapper, ZtKhBj> implements IZtKhBjService {

    @Autowired
    private IZtLjbjService ztLjbjService;

    /**
     * 根据id 删除数据
     * @param id
     */
    @Override
    public void myRemoveById(String id) {
        this.removeById(id);
        ztLjbjService.removeByMainId(id);
    }

    @Override
    public void myRemoveByIds(List<String> ids) {
        this.removeByIds(ids);
        ztLjbjService.removeByMainIds(ids);
    }


    /**
     * 设置详细信息
     * @param record
     */
    @Override
    public void setInfo(ZtKhBj record) {
        List<ZtLjbj> ljList = ztLjbjService.getInfoListByMainId(record.getId());
        // 计算数据状态
        Integer ybjNum =0;
        Integer totalNum =0;
        Integer ljNum =0;
        Double fyTotal =0.0;
        for (ZtLjbj ljbj : ljList) {
            fyTotal += ljbj.getZfy();
            ljNum += ljbj.getNum();
            if (BJStateEnum.RGSHWC.getValue().equals(ljbj.getState())){
                ybjNum++;
            }
            totalNum++;
        }
        // 保留2位小数
        fyTotal = ChatVoFactoryUtil.roundHalfUpDecimals(fyTotal,2);
        record.setYbjNum(ybjNum);
        record.setTotalNum(totalNum);
        record.setLjNum(ljNum);
        record.setFyTotal(fyTotal);
    }
}
