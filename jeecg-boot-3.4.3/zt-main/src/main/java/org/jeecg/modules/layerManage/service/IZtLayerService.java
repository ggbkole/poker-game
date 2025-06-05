package org.jeecg.modules.layerManage.service;

import org.jeecg.modules.layerManage.entity.ZtLayer;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 图层属性表
 * @Author: jeecg-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
public interface IZtLayerService extends IService<ZtLayer> {

    /**
     * 根据用户名查询授权的图层数据
     * @param username
     * @return
     */
    List<ZtLayer> listByUsername(String username);

    /**
     * 获取当前用户的查询授权的图层数据
     * @return
     */
    List<ZtLayer> listByUser();
}
