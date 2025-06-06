package org.jeecg.modules.ZtKhBj.service.impl;

import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.mapper.ZtKhBjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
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
}
