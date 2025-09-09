package org.jeecg.modules.bjConfig.ZtJccb.service;

import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccbJt;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 机床成本阶梯
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface IZtJccbJtService extends IService<ZtJccbJt> {

    /**
     * 根据主表id 删除数据
     * @param mainId
     */
    void removeByMainId(String mainId);

    /**
     * 更具主表ids 级联删除数据
     * @param mainIds
     */
    void removeByMainIds(List<String> mainIds);

    /**
     * 根据主表id 分组查询
     * @param mainIds
     * @return
     */
    Map<String, List<ZtJccbJt>> getMapList(List<String> mainIds);

    /**
     * 根据主表id 查询列表
     * @param mainId
     * @return
     */
    List<ZtJccbJt> listbyMainId(String mainId);
}
