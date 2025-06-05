package org.jeecg.common.system.util;

import org.jeecg.common.util.SpringContextUtils;

import java.util.Map;

/**
 * 数据规则工具类
 * @author 13603
 */
public class ZtDataRuleUtils {
   private static final String ZT_SUPER_QUERY ="zt_super_query";

    /**
     * 获取请求对应的数据权限规则
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static synchronized Map<String, String[]> getDataRuleConfig() {
        return (Map<String, String[]>)SpringContextUtils.getHttpServletRequest().getAttribute(ZT_SUPER_QUERY);
    }

    /**
     * 设置请求对应的数据权限规则 ZtCommonConstant
     * @param map
     */
    public static synchronized void setDataRuleConfig(Map<String, String[]> map) {
        SpringContextUtils.getHttpServletRequest().setAttribute(ZT_SUPER_QUERY,map);
    }

}
