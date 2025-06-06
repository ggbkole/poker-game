package org.jeecg.modules.bjConfig.util;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 成本匹配工具
 * @author 13603
 */
@Component
public class CbMatchUtil {

    @Autowired
    private Map<String,CbMatchInterface> cbMatchMap;

    /**
     * 获取排序的处理
     * @return
     */
    public List<CbMatchInterface> getSortedByCustomPriority() {
        List<CbMatchInterface> implementations = new ArrayList<>(cbMatchMap.values());
        implementations.sort((impl1, impl2) -> {
            MatchPriority p1 = AopUtils.getTargetClass(impl1).getAnnotation(MatchPriority.class);
            MatchPriority p2 = AopUtils.getTargetClass(impl2).getAnnotation(MatchPriority.class);
            int priority1 = p1 != null ? p1.value() : 0;
            int priority2 = p2 != null ? p2.value() : 0;
            return Integer.compare(priority1, priority2);
        });
        return implementations;
    }


}
