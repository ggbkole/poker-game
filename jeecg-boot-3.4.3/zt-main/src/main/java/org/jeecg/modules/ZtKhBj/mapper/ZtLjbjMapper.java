package org.jeecg.modules.ZtKhBj.mapper;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface ZtLjbjMapper extends BaseMapper<ZtLjbj> {

    public List<ZtLjbj> getHasOrderList(@Param(Constants.WRAPPER) Wrapper<ZtLjbj> queryWrapper );

    public IPage<ZtLjbj>  getHasOrderPageList(IPage<ZtLjbj> page,@Param(Constants.WRAPPER) Wrapper<ZtLjbj> queryWrapper );

    /**
     * 查询试制号 和零件名称重复的数据
     * @return
     */
    List<Map<String, String>> queryCf();
}
