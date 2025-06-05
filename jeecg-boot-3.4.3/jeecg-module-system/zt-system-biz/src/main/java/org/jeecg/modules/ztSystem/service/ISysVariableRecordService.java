package org.jeecg.modules.ztSystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.entity.SysVariableRecord;

/**
 * @Description: 系统变量记录表
 * @Author: jeecg-boot
 * @Date:   2023-01-31
 * @Version: V1.0
 */
public interface ISysVariableRecordService extends IService<SysVariableRecord> {

    Boolean saveOne(SysVariableRecord sysVariableRecord);

    /**
     * 根据code 删除数据
     * @param templateCode
     * @return
     */
    Boolean removeByCode(String templateCode);

}
