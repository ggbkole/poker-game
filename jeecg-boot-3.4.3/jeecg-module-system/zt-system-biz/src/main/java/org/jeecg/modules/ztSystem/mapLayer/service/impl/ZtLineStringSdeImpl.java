package org.jeecg.modules.ztSystem.mapLayer.service.impl;

import org.jeecg.modules.ztSystem.mapLayer.entity.LineStringGeometry;

/**
 * LineString 线类型 上层服务类
 * @author 13603
 */
public class ZtLineStringSdeImpl  extends ZtSdeImpl<LineStringGeometry>  {

    public ZtLineStringSdeImpl(String url) {
        super(url,LineStringGeometry.class);
    }

    public ZtLineStringSdeImpl(String url,Class<?> beanClazz) {
        super(url,LineStringGeometry.class,beanClazz);
    }
}
