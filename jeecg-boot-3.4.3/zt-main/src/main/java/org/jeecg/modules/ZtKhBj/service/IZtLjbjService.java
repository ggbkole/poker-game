package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtLjbjService extends IService<ZtLjbj> {

    /**
     * 根据主表id 删除数据
     * @param id
     */
    void removeByMainId(String id);


    /**
     * 根据主表ids 删除数据
     * @param ids
     */
    void removeByMainIds(List<String> ids);

    /**
     * 识别数据
     * @param file
     */
    void sbZipData(MultipartFile file,String id);

    /**
     * 识别数据
     * @param file
     */
    void sbZipData(File file, String id);


    /**
     * 开始给 某个零件报价
     * @param id
     */
    void startBj(String id);

}
