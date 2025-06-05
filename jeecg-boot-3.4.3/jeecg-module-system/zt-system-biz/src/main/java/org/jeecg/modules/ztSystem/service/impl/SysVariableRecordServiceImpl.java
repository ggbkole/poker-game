package org.jeecg.modules.ztSystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ztSystem.entity.SysVariableRecord;
import org.jeecg.modules.ztSystem.mapper.SysVariableRecordMapper;
import org.jeecg.modules.ztSystem.service.ISysVariableRecordService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 系统变量记录表
 * @Author: jeecg-boot
 * @Date:   2023-01-31
 * @Version: V1.0
 */
@Service
public class SysVariableRecordServiceImpl extends ServiceImpl<SysVariableRecordMapper, SysVariableRecord> implements ISysVariableRecordService {

    @Override
    public Boolean saveOne(SysVariableRecord sysVariableRecord) {
        QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysVariableRecord::getCode,sysVariableRecord.getCode());
        SysVariableRecord item = this.getOne(queryWrapper);
        if(item==null) {
            return this.save(sysVariableRecord);
        }
        return false;
    }

    @Override
    public Boolean removeByCode(String templateCode) {
        QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysVariableRecord::getCode,templateCode);
        return this.remove(queryWrapper);
    }
}
