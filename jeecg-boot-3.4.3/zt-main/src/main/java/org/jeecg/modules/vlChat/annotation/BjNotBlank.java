package org.jeecg.modules.vlChat.annotation;


import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 作用实体类字段 给 ZtLjbj 使用 主要标记哪些是报价必须不能为空的
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface BjNotBlank {
}
