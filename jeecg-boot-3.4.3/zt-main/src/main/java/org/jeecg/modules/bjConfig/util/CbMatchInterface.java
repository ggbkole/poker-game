package org.jeecg.modules.bjConfig.util;

import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.vlChat.vo.TuzhiData;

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
}
