package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.entity.ZtFileUpload;
import org.jeecg.modules.ZtKhBj.mapper.ZtFileUploadMapper;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;
import org.jeecg.modules.config.TaskData;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 文件上传记录表
 * @Author: jeecg-boot
 * @Date:   2025-09-16
 * @Version: V1.0
 */
@Service
public class ZtFileUploadServiceImpl extends ServiceImpl<ZtFileUploadMapper, ZtFileUpload> implements IZtFileUploadService {

    /**
     * 新增一个文件上传记录
     * @param taskData
     */
    @Override
    public void add(TaskData taskData) {
        ZtFileUpload ztFileUpload = new ZtFileUpload();
        ztFileUpload.setPid(taskData.getId());
        ztFileUpload.setName(taskData.getName());
        ztFileUpload.setAbsolutePath(taskData.getAbsolutePath());
        this.save(ztFileUpload);
    }

    /**
     * 更具
     * @param id
     */
    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtFileUpload> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtFileUpload::getPid, id);
        this.remove(queryWrapper);
    }
}
