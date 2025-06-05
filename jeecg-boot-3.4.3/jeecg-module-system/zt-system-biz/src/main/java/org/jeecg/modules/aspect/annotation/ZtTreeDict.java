package org.jeecg.modules.aspect.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author 13603
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ZtTreeDict {
    /**
     * 方法描述:  数据code
     * 作    者： xue
     * @return 返回类型： String
     */
    String dicCode();

    /**
     * 方法描述:  pCode
     * 作    者： xue
     * @return 返回类型： String
     */
    String pCode();

    /**
     * 方法描述:  数据Text
     * 作    者： xue
     * @return 返回类型： String
     */
    String dicText() default "";

    /**
     * 方法描述: 数据字典表
     * @return 返回类型： String
     */
    String dictTable() default "";
}
