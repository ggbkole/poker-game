package org.jeecg.modules.aspect.annotation;
import java.lang.annotation.*;

/**
 * 防止重复提交的注解  TODO xue 提交限制拦截注解
 * @author 13603
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface ZtLimitSubmit {
    String key() ;
    /**
     * 默认 10s
     */
    int limit() default 10;

    /**
     * 请求完成后 是否一直等待
     * true则等待
     * @return
     */
    boolean needAllWait() default true;
}
