package org.jeecg.modules.commonTj.service;

import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.commonTj.vo.TjVo;
import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;

import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
public interface ZtCommonTjService {
    /**
     * 检查合法性
     * @param list
     */
    void check(List<TjVo> list);

    /**
     * 检查合法性
     * @param item
     */
    void check(TjVo item);

    /**
     * 等到一个计数的统计数据
     * @param tjVo
     * @return
     */
    Double getNum(TjVo tjVo);

    Map<String, Object> getNumMap(TjVo tjVo);

    /**
     * 获取一个分组的统计数据
     * @param tjVo
     * @return
     */
    List<Map<String, Object>> getGroup(TjVo tjVo);

    /**
     * 得到一个统计的数据
     * @param tjVo
     * @return
     */
    Object get(TjVo tjVo);

    /**
     * 获取多个统计数据
     * @param list
     * @return
     */
    Map<String,Object> get(List<TjVo> list);

    Map<String,Object> get(List<TjVo> list,List<ZtTjInfoVo.ParamOne> paramOneList);

    /**
     * 根据表名获取表信息
     * @param tableName
     * @return
     */
    public List<Map<String,Object>> getTableInfoList(String tableName);

    /**
     * 获取所有的表
     * @return
     */
    List<DictModel> getAllTable();
}
