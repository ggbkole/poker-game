package org.jeecg.modules.excel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 该实体类使用 什么要检查校验
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
public @interface ZtExcelCheckCode {


    /**
     *   @Component("qyglExcelCheck")
     *  Excel 具体校验的实现 implements ZtExcelBeanCheck<T> 的类上的 Component 的值
     * @return
     */
    String value();
}
