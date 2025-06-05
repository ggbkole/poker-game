package org.jeecg.modules.myValidator;

import org.jeecg.modules.myValidator.ComLinkValidator;
import org.springframework.messaging.handler.annotation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.validation.Constraint;

/**
 * @author 13603
 */
@Target({ElementType.FIELD})
@Retention(value = RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { ComLinkValidator.class })
@Documented
public @interface ComLinkCheckCode {
    String message() default "值未在后台中定义";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
