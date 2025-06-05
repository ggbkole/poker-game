package org.jeecg.modules.aspect.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 标记在控制层方法上 表示 该方法外部用户可以访问
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ZtOutSideUser {
}
