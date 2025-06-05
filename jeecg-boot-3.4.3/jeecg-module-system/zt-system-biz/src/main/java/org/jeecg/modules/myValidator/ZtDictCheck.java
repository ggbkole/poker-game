package org.jeecg.modules.myValidator;

import org.springframework.messaging.handler.annotation.Payload;

import javax.validation.Constraint;
import java.lang.annotation.*;

/**
 * @author 13603
 */
@Target({ElementType.FIELD})
@Retention(value = RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { ZtDictValidator.class })
@Documented
public @interface ZtDictCheck {
    String message() default "值未在后台中定义";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};


    /**
     * 方法描述:  数据code
     * @return 返回类型： String
     */
    String dicCode();

    /**
     * 方法描述: 数据字典表
     */
    String dictTable() default "";
}
