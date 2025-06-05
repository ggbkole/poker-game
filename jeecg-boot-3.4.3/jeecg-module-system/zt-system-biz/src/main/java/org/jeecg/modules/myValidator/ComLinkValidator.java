package org.jeecg.modules.myValidator;


import org.jeecg.modules.enums.ComLinkEnum;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 自定义的参数校验器
 * @author 13603
 */
public class ComLinkValidator implements ConstraintValidator<ComLinkCheckCode, String> {


    /**
     * public void initialize(ComLinkCheckCode constraintAnnotation)  // 可以获取注解上的配置的值
     * 自定义校验器
     * @param value object to validate
     * @param context context in which the constraint is evaluated
     *
     * @return
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return ComLinkEnum.checkValueExist(value);
    }
}
