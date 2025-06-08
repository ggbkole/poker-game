package org.jeecg.modules.bjConfig.util;

import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.vlChat.vo.TuzhiData;

import java.util.Map;

/**
 * 成本匹配接口声明
 * @author 13603
 */
public interface CbMatchInterface {

    /**
     * 匹配执行
     * @param item
     * @param tuzhiData
     * @return
     */
    void matchExecute(ZtLjbj item, TuzhiData tuzhiData);


    /**
     * 计算报价 并插入报价明细
     * @param item  零件表
     * @param map 存储每一个环节匹配到的 数据
     * @param fyMap 存储每一个环节 计算出来的费用数据
     * @param px 排序
     */
    void computeBj(ZtLjbj item, Map<FyTypeEnum,Object> map, Map<FyTypeEnum, ZtFymx> fyMap, int px);
}
