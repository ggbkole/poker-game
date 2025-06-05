package org.jeecg.common.aspect.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * @author xue  数据规则权限
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface ZtPermissionData {
    /**
     * 暂时没用
     * @return
     */
    String value() default "";

    /**
     * 配置菜单数据权限 区分那一条数据的唯一值
     */
    String id() default "";
    /**
     * 配置菜单的组件路径,用于数据权限
     */
    String pageComponent() default "";
}
