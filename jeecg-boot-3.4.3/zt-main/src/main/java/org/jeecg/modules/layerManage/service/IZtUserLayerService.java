package org.jeecg.modules.layerManage.service;

import org.jeecg.modules.layerManage.entity.ZtUserLayer;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 用户图层表
 * @Author: jeecg-boot
 * @Date:   2023-09-25
 * @Version: V1.0
 */
public interface IZtUserLayerService extends IService<ZtUserLayer> {

    /**
     * 查询全部符合条件的数据
     * @return
     */
    Map<String,ZtUserLayer> mapAll();

    /**
     * 从缓存中获取数据  会减少剩余次数
     * @param id
     * @return
     */
    ZtUserLayer getCacheById(String id);

    /**
     * 从缓存中获取数据
     * @param id
     * @return
     */
    ZtUserLayer getUserLayerById(String id);


    /**
     * 更新所有缓存中的数据
     */
    public void updateAllCache();

    /**
     * 删除所有相关缓存
     */
    public void deleteAllCache();

    /**
     * 重置剩余数
     */
    public void resetResidueNum();
}
