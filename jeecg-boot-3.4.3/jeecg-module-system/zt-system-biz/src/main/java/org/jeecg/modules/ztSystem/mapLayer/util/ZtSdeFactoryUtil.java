package org.jeecg.modules.ztSystem.mapLayer.util;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtGeometry;
import org.jeecg.modules.ztSystem.mapLayer.entity.LineStringGeometry;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;
import org.jeecg.modules.ztSystem.mapLayer.entity.PointGeometry;
import org.jeecg.modules.ztSystem.mapLayer.entity.PolygonGeometry;
import org.jeecg.modules.ztSystem.mapLayer.service.ZtSdeService;
import org.jeecg.modules.ztSystem.mapLayer.service.impl.ZtSdeImpl;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * sde工厂类
 * @author 13603
 */
@Slf4j
public class ZtSdeFactoryUtil {



    /**
     * 存储所有注册的ZtSdeService  键是表名 值是ZtSdeService
     */
    private static Map<String,ZtSdeService> map = new HashMap<>();

    /**
     * 点类型
     */
    public static final Class<? extends MapGeometry>  POINT = PointGeometry.class;
    /**
     * 线类型
     */
    public static final Class<? extends MapGeometry>  LINE =  LineStringGeometry.class;
    /**
     * 面
     */
    public static final Class<? extends MapGeometry>  POLYGON = PolygonGeometry.class;


    /**
     * 向ZtSdeFactoryUtil 注册一个ZtSdeService 根据表名获取对应的ZtSdeService
     * @param url
     * @param clazz
     * @param beanClazz
     * @return
     */
    public static ZtSdeService registerSde(String url, Class<? extends MapGeometry> clazz, Class<?> beanClazz){
        // 获取obj是否存在表名字段
        TableName tableAn = beanClazz.getAnnotation(TableName.class);
        if (tableAn ==null || StringUtils.isBlank(tableAn.value())){
            throw new JeecgBootException("传递的实体类，没有TableName注解，无法注册sde操作类！！！");
        }
        String tableName = tableAn.value();
        if (map.get(tableName)!=null){
            throw new JeecgBootException("该表已经注册了对应的sde操作类，请勿重复注册！！！");
        }

        ZtSdeService ztSde = new ZtSdeImpl<>(url, clazz,beanClazz);
        map.put(tableName,ztSde);
        return ztSde;
    }

    /**
     * 注册一个 类型根据一个标注了注解的实体类
     * @param beanClazz
     * @return
     */
    public static ZtSdeService registerSdeByYml(Class<?> beanClazz){
        ZtGeometry geometry = beanClazz.getAnnotation(ZtGeometry.class);
        if (geometry ==null || geometry.geometryType()==null){
            throw new JeecgBootException("传递的实体类，需ZtGeometry注解，且值必需都不为空");
        }
        // 获取obj是否存在表名字段
        TableName tableAn = beanClazz.getAnnotation(TableName.class);
        if (tableAn ==null || StringUtils.isBlank(tableAn.value())){
            throw new JeecgBootException("传递的实体类，没有TableName注解，无法注册sde操作类！！！");
        }
        String tableName = tableAn.value();
        if (map.get(tableName)!=null){
            throw new JeecgBootException("该表已经注册了对应的sde操作类，请勿重复注册！！！");
        }
        ZtSdeImpl ztSde = new ZtSdeImpl<>("", geometry.geometryType(),beanClazz);
        CompletableFuture.runAsync(() -> {
            ApplicationContext context = SpringContextUtils.getApplicationContextWithRetry().orElseThrow(() -> new JeecgBootException("无法获取ApplicationContext"));
            Environment env = context.getEnvironment();
            String urlValue = env.getProperty("zt.sdeUrl." + tableName);
            ztSde.getSdeUtil().setUrl(urlValue);
            log.info("初始化表{}：对应的sde地址:{}",tableName,urlValue);
        });
        map.put(tableName,ztSde);
        return ztSde;
    }


    /**
     * 注册一个 类型根据一个标注了注解的实体类
     * @param beanClazz
     * @return
     */
    public static ZtSdeService registerSde(Class<?> beanClazz){
        ZtGeometry geometry = beanClazz.getAnnotation(ZtGeometry.class);
        if (geometry ==null || StringUtils.isBlank(geometry.value()) || geometry.geometryType()==null){
            throw new JeecgBootException("传递的实体类，需ZtGeometry注解，且值必需都不为空");
        }
        return registerSde(geometry.value(),geometry.geometryType(),beanClazz);
    }


    /**
     * 根据表名获取注册的sde 操作类
     * @param tableName
     * @return
     */
    public static ZtSdeService getRegisterSde(String tableName){
        return map.get(tableName);
    }


    /**
     * 创建sde 操作类
     * @param url
     * @param clazz
     * @return
     */
    public static ZtSdeService createSdeService(String url, Class<? extends MapGeometry> clazz){
        return new ZtSdeImpl<>(url, clazz);
    }

    /**
     *
     * @param url 图层地址
     * @param clazz 类型  点 线 面 对应实体类.class
     * @param beanClazz 属性表对应的 实体类
     * @return
     */
    public static ZtSdeService createSdeService(String url, Class<? extends MapGeometry> clazz,Class<?> beanClazz){
        return new ZtSdeImpl<>(url, clazz,beanClazz);
    }



}
