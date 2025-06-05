package org.jeecg.modules.aspect.annotation.comLink;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 字段映射注解
 * 在通用 关联表上映射使用
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ZtFieldMapping {
    /**
     * 字段名
     * @return
     */
    String value();

    String tableName() default "";
}
