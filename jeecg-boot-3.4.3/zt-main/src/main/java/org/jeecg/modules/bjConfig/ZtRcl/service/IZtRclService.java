package org.jeecg.modules.bjConfig.ZtRcl.service;

import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;

import java.util.List;

/**
 * @Description: 热处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtRclService extends IService<ZtRcl> , CbMatchInterface {

    /**
     * 获取热处理和其别名的列表
     * @return
     */
    List<ZtRcl> getRclList();

    void myRemoveByIds(List<String> ids);

    void myRemoveById(String id);

    List<ZtRcl> xsdQuery(String name);
}
