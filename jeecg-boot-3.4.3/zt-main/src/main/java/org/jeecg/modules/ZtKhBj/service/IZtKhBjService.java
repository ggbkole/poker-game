package org.jeecg.modules.ZtKhBj.service;

import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtKhBjService extends IService<ZtKhBj> {



    /**
     *根据id 删除数据
     * @param id
     */
    void myRemoveById(String id);

    /**
     *根据id 删除数据
     * @param ids
     */
    void myRemoveByIds(List<String> ids);

    /**
     * 设置详细信息
     * @param record
     */
    void setInfo(ZtKhBj record);


    /**
     * 获取所有识别的列表id
     * @return
     */
    List<String> getSpIdList();

    /**
     * 增加一个单号
     */
    void mySave(ZtKhBj ztKhBj);


    /**
     * 根据试制号 查询一条数据
     * @param str
     * @return
     */
    ZtKhBj getSzh(String str);

    /**
     * 查询试制号 和主表不一致的数据id,还有零件名称重复的数据 main_id
     * @return
     */
    List<String> getErrorList();

    /**
     * 根据番号和 客户名称 查询对应的分组如果没有就创建后返回分组信息
     * @param fh
     * @param kh
     * @return
     */
    ZtKhBj queryOrSave(String fh, String kh);
}
