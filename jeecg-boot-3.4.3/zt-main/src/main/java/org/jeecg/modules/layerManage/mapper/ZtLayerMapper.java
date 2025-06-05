package org.jeecg.modules.layerManage.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.ztSystem.entity.SysTag;

/**
 * @Description: 图层属性表
 * @Author: jeecg-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
public interface ZtLayerMapper extends BaseMapper<ZtLayer> {
    List<ZtLayer> listByRoId(@Param("roleId") String roleId);
}
