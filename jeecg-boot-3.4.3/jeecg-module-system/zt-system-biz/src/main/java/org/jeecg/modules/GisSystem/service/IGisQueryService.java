package org.jeecg.modules.GisSystem.service;

import org.jeecg.modules.GisSystem.entity.GisQuery;

/**
 * 图层查询处理
 * @author 13603
 */
public interface IGisQueryService {
    /**
     * 查询图层数据返回
     * @param url 地址
     * @param query 查询条件
     * @return
     */
     <T> T query(String url, GisQuery query, Class<T> clazz);
}
