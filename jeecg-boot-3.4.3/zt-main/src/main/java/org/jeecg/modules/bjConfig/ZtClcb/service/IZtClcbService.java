package org.jeecg.modules.bjConfig.ZtClcb.service;

import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;

import java.util.List;

/**
 * @Description: 材料成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtClcbService extends IService<ZtClcb>,CbMatchInterface {

    /**
     * 根据材料名称 获取材质类型
     * @param clName
     * @return
     */
    String getCzlxByczmc(String clId);

    /**
     * 装填 材料类型 别名
     * @param records
     */
    void setClbmList(List<ZtClcb> records);

    /**
     * 设置价格明细
     * @param records
     */
    void setClJgmxList(List<ZtClcb> records);

    /**
     * 获取材料成本的所有列表 包括附表的别名
     * @return
     */
    List<ZtClcb> getClbmList();

    void myRemoveByIds(List<String> ids);

    void myRemoveById(String id);

    /**
     * 获取详细信息
     * @param id
     * @return
     */
    ZtClcb getInfoById(String id);

    /**
     * 保存详细信息
     * @param ztClcb
     */
    Boolean saveInfo(ZtClcb ztClcb);

    /**
     * 更新保存信息
     * @param ztClcb
     * @return
     */
    Boolean updateInfoById(ZtClcb ztClcb);

    /**
     * 相似度查询
     * @param name
     * @return
     */
    List<ZtClcb> xsdQuery(String czlx,String name);
}
