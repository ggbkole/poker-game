package org.jeecg.modules.aspect.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author 13603
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ZtDelectRoleTag {
    /**
     * sys_role_tag 表的 code
     * @return
     */
    String code() default "";


    /**
     * sys_role_tag 表的 table_name
     * @return
     */
    String table() default "";
}
