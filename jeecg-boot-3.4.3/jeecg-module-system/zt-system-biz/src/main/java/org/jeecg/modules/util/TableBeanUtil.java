package org.jeecg.modules.util;

import com.baomidou.mybatisplus.annotation.TableName;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtGeometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 系统 表实体 工具类 获取到系统所有标记了 @TableName("") 的所有实体类
 * @author 13603
 */
@Component
public class TableBeanUtil {

    private final ApplicationContext applicationContext;

    /**
     * 记录所有实体类的表Map
     */
    private static  Map<String,Class<?>> tableMap;

    @Autowired
    public TableBeanUtil(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 根据表名获取 实体类的class
     * @param tableName
     * @return
     */
    public Class<?> getClassByTableName(String tableName){
        return this.getTableMap().get(tableName);
    }

    public Map<String,Class<?>> getTableMap(){
        if (tableMap==null){
            // 如果为空先获取
            tableMap = this.getAllTableName();
        }
        return tableMap;
    }


    /**
     * 根据表名 获取实体类的所有字段
     * @param tableName
     * @return
     */
    public Field[] getAllFields(String tableName) {
        List<Field> fieldList = new ArrayList<>();
        Class<?> clazz = this.getClassByTableName(tableName);
        while (clazz != null) {
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        Field[] fields = new Field[fieldList.size()];
        fieldList.toArray(fields);
        return fields;
    }

    /**
     * 获取实体类的 所有的字段
     * @param clazz
     * @return
     */
    public static Field[] getAllFields(Class<?> clazz) {
        List<Field> fieldList = new ArrayList<>();
        while (clazz != null) {
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        Field[] fields = new Field[fieldList.size()];
        fieldList.toArray(fields);
        return fields;
    }


    /**
     * 检查表是否存在
     * @param tableName 表名
     * @return
     */
    public Boolean checkTable(String tableName){
        return this.getClassByTableName(tableName) != null;
    }

    /**
     * 检查表字段 是否存在
     * @param tableName  表名
     * @param fieldName  字段名
     * @return
     */
    public Boolean checkTableAndField(String tableName,String fieldName){
        return this.getTableField(tableName, fieldName)!=null;
    }

    /**
     * 根据表名 字段 获取 Field
     * @param tableName  表名
     * @param fieldName  字段名
     * @return
     */
    public Field getTableField(String tableName,String fieldName){
        Field[] allFields = this.getAllFields(tableName);
        for (Field field : allFields) {
            if (field.getName().equals(fieldName)){
                return field;
            }
        }
        return null;
    }



    /**
     * 获取所有标记了@TableName注解的实体类
     */
    private Map<String,Class<?>> getAllTableName() {
        Map<String,Class<?>> map =new HashMap<>();

        try {
            // 获取启动类所在的包名
            String basePackage = getBasePackage();
            // 创建扫描器
            ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
            // 只扫描带有@TableName注解的类
            scanner.addIncludeFilter(new AnnotationTypeFilter(TableName.class));
            // 扫描指定包下的类
            Set<BeanDefinition> beanDefinitionSet = scanner.findCandidateComponents(basePackage);
            // 转换为Class对象
            for (BeanDefinition beanDefinition : beanDefinitionSet) {
                Class<?> beanClazz = Class.forName(beanDefinition.getBeanClassName());
                TableName tableName = beanClazz.getAnnotation(TableName.class);
                String tableNameStr = tableName.value();
                map.put(tableNameStr,beanClazz);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan @TableName entities", e);
        }
        return map;
    }


    /**
     * 获取启动类所在的包名
     */
    private String getBasePackage() {
        // 获取所有带有@SpringBootApplication注解的bean
        String[] beanNames = applicationContext.getBeanNamesForAnnotation(SpringBootApplication.class);
        if (beanNames.length > 0) {
            Object bean = applicationContext.getBean(beanNames[0]);
            return bean.getClass().getPackage().getName();
        }
        throw new RuntimeException("No SpringBootApplication found");
    }



}
