package org.jeecg.modules.ztSystem.mapLayer.annotation;

/**
 * @author 13603
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 字段映射注解
 * 映射地图 数据库字段
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ZtMapFieldMapping {

    /**
     * 映射字段名
     * @return
     */
    String value();

    /**
     * 是否对应 图层主键id
     * @return
     */
    boolean isId() default false;
}
