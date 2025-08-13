package org.jeecg.modules.bjConfig.ZtClcb.service;

import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClJgmx;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 材料价格明细
 * @Author: jeecg-boot
 * @Date:   2025-08-12
 * @Version: V1.0
 */
public interface IZtClJgmxService extends IService<ZtClJgmx> {

    void removeByMainId(String id);

    List<ZtClJgmx> getListByMainId(String id);

    /**
     * 根据主表id 获取分组的书
     * @param clIdList
     * @return
     */
    Map<String, List<ZtClJgmx>> getMapByMainId(List<String> clIdList);
}
