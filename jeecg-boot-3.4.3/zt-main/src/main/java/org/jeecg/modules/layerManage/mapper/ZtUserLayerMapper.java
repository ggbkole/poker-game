package org.jeecg.modules.layerManage.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.layerManage.entity.ZtUserLayer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 用户图层表
 * @Author: jeecg-boot
 * @Date:   2023-09-25
 * @Version: V1.0
 */
public interface ZtUserLayerMapper extends BaseMapper<ZtUserLayer> {

    /**
     *
     * @return
     */
    List<ZtUserLayer> getUserLayers();


    void resetResidueNum();
}
