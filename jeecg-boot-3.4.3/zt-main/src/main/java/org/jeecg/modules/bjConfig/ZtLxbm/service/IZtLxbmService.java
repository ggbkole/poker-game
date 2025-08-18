package org.jeecg.modules.bjConfig.ZtLxbm.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;
import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.vlChat.vo.TuzhiData;

import java.util.List;
import java.util.Map;

/**
 * 存储 材料 和 热处理 表面处理的 所有的别名 根据type 区分对应枚举为 BjlxEnum
 * @Description: 类型别名表
 * @Author: jeecg-boot
 * @Date:   2025-08-07
 * @Version: V1.0
 */
public interface IZtLxbmService extends IService<ZtLxbm> {

    /**
     * 根据材料类型 获取 全部的别名
     * @param cl
     * @return
     */
    List<ZtLxbm> getListByType(BjlxEnum cl);

    /**
     * 根据材料类型 和主表id 获取全部别名 并分组
     * @param cl
     * @return
     */
    Map<String, List<ZtLxbm>> getMapByTypeAndMainIds(BjlxEnum cl, List<String> clIdList);

    /**
     * 获取相似度最高的材料
     * @param cl
     * @param clbmList
     * @return
     */
    ZtClcb getSimilarityCl(String cl, List<ZtClcb> clbmList, TuzhiData tuzhiData);


    public double getSsdMax(String name, List<String> names, String keyWord);

    /**
     * 获取相似度最高的表面处理
     * @param name 表面处理名称
     * @param bmclList
     * @return
     */
    ZtBmcl getSimilarityBmcl(String name, List<ZtBmcl> bmclList, TuzhiData tuzhiData);
    ZtBmcl getSimilarityBmcl2(String name, List<ZtBmcl> bmclList, TuzhiData tuzhiData);


    /**
     * 获取相似度最高的热处理名称
     * @param name 热处理名称
     * @param rclList
     * @return
     */
    ZtRcl getSimilarityRcl(String name, List<ZtRcl> rclList, TuzhiData tuzhiData);


    /**
     * 主表删除 别名表也跟着删除
     * @param id
     */
    void removeByMainId(String id);
}
