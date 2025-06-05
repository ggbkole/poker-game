package org.jeecg.modules.myValidator;

import javax.validation.Constraint;
import java.lang.annotation.*;

/**
 * 填加到文件字段上 返回全文件的全路径名
 * @author 13603
 */
@Target({ElementType.FIELD})
@Retention(value = RetentionPolicy.RUNTIME)
@Documented
public @interface ZtFilePath {
}
