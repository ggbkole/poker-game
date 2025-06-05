package org.jeecg.modules.vlChat.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiChat {
    /**
     * 名称
     * @return
     */
    String value() default "";

    /**
     * 类型
     * @return
     */
    String type();

    /**
     * 描述
     */
    String description() default "";
}
