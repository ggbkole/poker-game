package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.function.BiConsumer;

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
     * 异步识别数据
     * @param file
     * @param id
     * @param startHandler
     * @param resultHandler
     */
    public  void sbZipDataAsync(File file, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler);


    /**
     * 异步识别数据
     * @param filePath
     * @param id
     * @param startHandler
     * @param resultHandler
     */
    public void sbZipDataAsync(String filePath, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler);


    /**
     * 根据id 删除数据
     * @param id
     */
    void myRemoveById(String id);

    /**
     * 根据ids 删除数据
     * @param ids
     */
    void myRemoveByIds(List<String> ids);

    /**
     * 设置费用明细
     * @param records
     */
    void setFymxList(List<ZtLjbj> records);

    /**
     * 根据主表id 获取详细的信息列表
     * @param id
     * @return
     */
    List<ZtLjbj> getInfoListByMainId(String id);

    /**
     * 更新报价
     * @param id
     */
    void updateBjById(String id, BJStateEnum type);

    /**
     * 根据id 获取详细信息
     * @param id
     * @return
     */
    ZtLjbj getInfoById(String id);
}
