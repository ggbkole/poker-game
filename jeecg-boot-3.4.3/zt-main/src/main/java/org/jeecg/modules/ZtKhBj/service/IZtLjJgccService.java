package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 零件加工时长
 * @Author: jeecg-boot
 * @Date:   2025-08-31
 * @Version: V1.0
 */
public interface IZtLjJgccService extends IService<ZtLjJgcc> {

    /**
     * 根据零件主表获取数据
     * @param id
     * @return
     */
    List<ZtLjJgcc> getListByMainid(String mainId);

    /**
     * 根据零件主表删除数据
     * @param id
     */
    void removeByMainId(String id);
}
