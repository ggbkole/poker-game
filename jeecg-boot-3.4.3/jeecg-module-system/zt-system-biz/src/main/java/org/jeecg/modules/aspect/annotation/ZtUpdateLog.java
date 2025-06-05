package org.jeecg.modules.aspect.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记在 Controller类上 表明 增加 删除 更新 需要记录日志记录
 * @author 13603
 */
@Target(ElementType.TYPE) // 注解用于类
@Retention(RetentionPolicy.RUNTIME) // 注解在运行时保留
public @interface ZtUpdateLog {
    /**
     * 表名
     * @return
     */
    String tableName();
}
