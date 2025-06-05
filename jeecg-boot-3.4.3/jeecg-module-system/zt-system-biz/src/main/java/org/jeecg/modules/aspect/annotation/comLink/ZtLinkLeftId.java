package org.jeecg.modules.aspect.annotation.comLink;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记是 对应CommonLink的左id
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public  @interface ZtLinkLeftId {
    /**
     *  对应CommonLink的左id 的表名
     * @return
     */
    String tableName() default "";

    String prefixName();

    /**
     * 类型 多 或者 一    LinkOne or LinkMany
     * @return
     */
    Class<?> type() default LinkMany.class;
}
