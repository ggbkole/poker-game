package org.jeecg.modules.ztSystem.mapLayer.service.impl;

import org.jeecg.modules.ztSystem.mapLayer.entity.PolygonGeometry;

/**
 * Polygon点类型 上层服务类
 *  @author 13603
 */
public class ZtPolygonSdeImpl extends ZtSdeImpl<PolygonGeometry> {

    public ZtPolygonSdeImpl(String url) {
        super(url,PolygonGeometry.class);
    }

    public ZtPolygonSdeImpl(String url,Class<?> beanClazz) {
        super(url,PolygonGeometry.class,beanClazz);
    }
}
