package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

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

    /**
     * 根据零件ids 获取分组的加工时长 AB面详细信息
     * @param ljIds
     * @return
     */
    Map<String, List<ZtLjJgcc>> getMapListByMainids(List<String> ljIds);
}
