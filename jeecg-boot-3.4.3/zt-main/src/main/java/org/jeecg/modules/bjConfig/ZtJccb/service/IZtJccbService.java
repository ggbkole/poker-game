package org.jeecg.modules.bjConfig.ZtJccb.service;

import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccb;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;

import java.util.List;

/**
 * @Description: 机床成本表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtJccbService extends IService<ZtJccb>, CbMatchInterface {


    /**
     * 根据尺寸和材质类型 匹配可以加工的机床列表 用单价升序排序
     * @param mpcc
     * @param clId
     * @return
     */
    public List<ZtJccb> matchJcList(String mpcc, String clId);

    /**
     * 根据id 级联删除数据
     * @param id
     */
    void myRemoveById(String id);


    /**
     * 批量 级联删除数据
     * @param list
     */
    void myRemoveByIds(List<String> list);

    /**
     * 设置 阶梯信息
     * @param records
     */
    void setInfo(List<ZtJccb> records);

    /**
     * 通过id 查询详细的信息
     * @param id
     * @return
     */
    ZtJccb getInfoById(String id);

    /**
     * 编辑详细信息
     * @param ztJccb
     */
    void updateInfoById(ZtJccb ztJccb);

    /**
     * 添加详细的信息
     * @param ztJccb
     */
    void saveInfo(ZtJccb ztJccb);
}
