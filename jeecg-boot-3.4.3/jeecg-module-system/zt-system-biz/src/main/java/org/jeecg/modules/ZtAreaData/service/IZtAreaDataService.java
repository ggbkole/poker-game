package org.jeecg.modules.ZtAreaData.service;

import org.jeecg.modules.ZtAreaData.entity.ZtAreaData;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 省市县区域
 * @Author: jeecg-boot
 * @Date:   2025-04-13
 * @Version: V1.0
 */
public interface IZtAreaDataService extends IService<ZtAreaData> {


    /**
     * 树节点的添加
     * @param ztAreaData
     * @return
     */
    Boolean treeSave(ZtAreaData ztAreaData);

    Boolean treeUpdateById(ZtAreaData ztAreaData);

    /**
     * 树节点的 删除 需要级联删除
     * @param id
     * @return
     */
    Boolean treeRemoveById(String id);

    /**
     * 查询树状接口
     * @param id
     * @return
     */
    List<ZtAreaData> queryTreeList(String id,Integer cj);
}
