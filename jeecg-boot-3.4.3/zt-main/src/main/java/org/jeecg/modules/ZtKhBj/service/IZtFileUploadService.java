package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtFileUpload;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.config.TaskData;

/**
 * @Description: 文件上传记录表
 * @Author: jeecg-boot
 * @Date:   2025-09-16
 * @Version: V1.0
 */
public interface IZtFileUploadService extends IService<ZtFileUpload> {

    /**
     * 新增一个文件上传记录
     * @param taskData
     */
    void add(TaskData taskData);

    /**
     * 根据主表id 删除上传文件的记录
     * @param id
     */
    void removeByMainId(String id);
}
