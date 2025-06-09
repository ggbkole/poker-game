package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 零件报价费用明细
 * @Author: jeecg-boot
 * @Date:   2025-06-07
 * @Version: V1.0
 */
public interface IZtFymxService extends IService<ZtFymx> {

    /**
     * 根据主表id 删除数据
     * @param id
     */
    void removeByMainId(String id);

    void removeByMainIds(List<String> ids);
}
