package org.jeecg.modules.aspect.annotation.comLink;

import org.jeecg.modules.enums.ComLinkEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ZtLinkCode {
    /**
     *  对应code
     * @return
     */
    ComLinkEnum value();
}
