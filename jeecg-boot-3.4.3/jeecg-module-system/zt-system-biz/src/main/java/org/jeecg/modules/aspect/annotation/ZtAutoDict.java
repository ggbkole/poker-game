package org.jeecg.modules.aspect.annotation;

import java.lang.annotation.*;

/**
 * @author 13603
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ZtAutoDict {
    /**
     * 暂时无用
     * @return
     */
    String value() default "";
}
