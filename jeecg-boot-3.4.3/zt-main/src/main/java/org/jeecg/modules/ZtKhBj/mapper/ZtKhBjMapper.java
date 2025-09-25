package org.jeecg.modules.ZtKhBj.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface ZtKhBjMapper extends BaseMapper<ZtKhBj> {

    /**
     * 查询所在分组下，存在与分组不一致的试制号
     * @return
     */
    public List<String> selectMainIdsWithInconsistentSzh();

}
