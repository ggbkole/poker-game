package org.jeecg.modules.layerManage.service;

import org.jeecg.modules.layerManage.entity.ZtFwKey;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 图层服务key
 * @Author: jeecg-boot
 * @Date:   2025-04-29
 * @Version: V1.0
 */
public interface IZtFwKeyService extends IService<ZtFwKey> {

    /**
     * 检查key 和图层id 是否有效 且绑定为同一用户
     * @param key
     * @param layerId
     * @return
     */
    ZtFwKey checkKeyAndLayerId(String key, String layerId);
}
