package org.jeecg.modules.bjConfig.ZtBmcl.service;

import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;

import java.util.List;

/**
 * @Description: 表面处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtBmclService extends IService<ZtBmcl> , CbMatchInterface {


    /**
     * 获取表面处理的所有列表 包括附表的别名
     * @return
     */
    List<ZtBmcl> getBmclList();

}
