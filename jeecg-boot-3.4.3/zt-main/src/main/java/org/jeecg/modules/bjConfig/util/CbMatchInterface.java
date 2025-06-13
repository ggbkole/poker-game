package org.jeecg.modules.bjConfig.util;

import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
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
     * 计算每一个环节的费用
     * @param item
     * @param bjAllDataVo
     */
    void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo);
}
