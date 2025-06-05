package org.jeecg.modules.ztSystem.mapLayer.annotation;

import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注实体类 用来配置创建的sde操作类
 * @author 13603
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ZtGeometry {
    //  目前是图层地址  后续可能改成 获取图层地址的唯一值字符串
    String value() default "";
    // 类型 点 线 面 类型
    Class<? extends MapGeometry> geometryType();

    /**
     * 坐标系编码
     * @return
     */
    int wkid() default 4326;
}
