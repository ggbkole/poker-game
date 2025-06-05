package org.jeecg.modules.ztSystem.mapLayer.service.impl;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtMapFeature;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtMapFieldMapping;
import org.jeecg.modules.ztSystem.mapLayer.service.SdeService;
import org.jeecg.modules.ztSystem.mapLayer.service.ZtSdeService;
import org.jeecg.modules.ztSystem.mapLayer.util.GisRestUtil;
import org.jeecg.modules.ztSystem.mapLayer.util.ZtSdeFactoryUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

/**
 * sde增删改查 统一实现类
 * @author 13603
 */
public class SdeServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M,T> implements SdeService<T> {

    /**
     * sde 操作类
     */
    public final ZtSdeService sdeService;

    @Autowired
    private GisRestUtil gisRestUtil;

    public SdeServiceImpl() {
        // 获取泛型类型 T
        Class<T> entityClass = (Class<T>) getEntityClazz();
        this.sdeService = ZtSdeFactoryUtil.registerSdeByYml(entityClass);
    }

    /**
     * 通过反射获取 T 的实际类型
     * @return
     */
    private Class<?> getEntityClazz() {
        Type type = this.getClass().getGenericSuperclass();
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            if (actualTypeArguments.length > 1) {
                // T 是第二个泛型参数
                return (Class<?>) actualTypeArguments[1];
            }
        }
        throw new IllegalStateException("无法获取泛型类型 T");
    }

    /**
     * 增加一个数据
     * @param entity
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeSave(T entity){
        try {
            String uid= IdWorker.getIdStr();
            Field idField = entity.getClass().getDeclaredField("id");
            // 设置字段可访问（防止 private 修饰符导致无法访问）
            idField.setAccessible(true);
            // 设置字段值
            idField.set(entity, uid);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        sdeService.addFeature(entity);
        return this.save(entity);
    }

    /**
     * 批量添加
     * @param list
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeSaveBatch(List<T> list){
        for (T entity : list) {
            try {
                String uid= IdWorker.getIdStr();
                Field idField = entity.getClass().getDeclaredField("id");
                // 设置字段可访问（防止 private 修饰符导致无法访问）
                idField.setAccessible(true);
                // 设置字段值
                idField.set(entity, uid);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        sdeService.addFeatures(list);
        return this.saveBatch(list);
    }



    /**
     * 修改数据
     * @param entity
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeUpdateById(T entity) {
        String id = this.getIdBy(entity);
        if (StringUtils.isBlank(id)){
            return false;
        }

        // 图层的主键
        Field mapField = getFieldsWithAnnotation(entity.getClass());
        mapField.setAccessible(true);
        String mapId =null;
        try {
            mapId = (String)mapField.get(entity);
            if (StringUtils.isBlank(mapId)){
                T item = this.getById(id);
                mapId = (String)mapField.get(item);
                mapField.set(entity, mapId);
            }
            sdeService.updateFeature(entity);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return this.updateById(entity);
    }


    /**
     *  批量修改数据
     * @param list
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeUpdateBatchById(List<T> list) {
        for (T entity : list) {
            String id = this.getIdBy(entity);
            if (StringUtils.isBlank(id)){
                return false;
            }

            // 图层的主键
            Field mapField = getFieldsWithAnnotation(entity.getClass());
            mapField.setAccessible(true);
            String mapId =null;
            try {
                mapId = (String)mapField.get(entity);
                if (StringUtils.isBlank(mapId)){
                    T item = this.getById(id);
                    mapId = (String)mapField.get(item);
                    mapField.set(entity, mapId);
                }

            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        sdeService.updateFeatures(list);
        return this.updateBatchById(list);
    }



    /**
     * 删除一个数据
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeRemoveById(String id){
        T item = this.getById(id);
        if (item==null){
            return false;
        }
        Field mapField = getFieldsWithAnnotation(item.getClass());
        mapField.setAccessible(true);
        try {
            String mapId = (String)mapField.get(item);
            if (StringUtils.isNotBlank(mapId)){
                sdeService.deleteById(mapId);
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return  this.removeById(id);
    }


    /**
     * 删除一个数据
     * @param item
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeRemoveById(T item){
        // 获取主键id
        String id = this.getIdBy(item);
        if (StringUtils.isBlank(id)){
            return false;
        }
        // 获取图层主键 并删除
        Field mapField = getFieldsWithAnnotation(item.getClass());
        mapField.setAccessible(true);
        try {
            String mapId = (String)mapField.get(item);
            if (StringUtils.isBlank(mapId)){
                T byId = this.getById(id);
                if (byId==null){
                    return false;
                }
                mapId = (String)mapField.get(byId);
            }
            if (StringUtils.isBlank(mapId)){
                sdeService.deleteById(mapId);
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        // 删除
        return  this.removeById(id);
    }



    /**
     * 批量删除
     * @param list
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sdeRemoveBatchByIds(List<String> list){
        // 检查
        if (list==null || list.size()==0){
            return false;
        }
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id",list);
        List<T> deleteList = this.list();
        if (deleteList==null || deleteList.size()==0){
            return false;
        }
        Field mapField = getFieldsWithAnnotation(deleteList.get(0).getClass());
        mapField.setAccessible(true);
        // 删除
        List<String> mapIds = new ArrayList<>();
        for (T t : deleteList) {
            try {
                String mapId = (String) mapField.get(t);
                if (StringUtils.isNotBlank(mapId)){
                    mapIds.add(mapId);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        // 删除
        sdeService.deleteByIds(mapIds);
        return this.removeBatchByIds(deleteList);
    }

    /**
     * 根据sde图层数据同步系统数据
     * @return
     */
    @Override
    public List<T> listBySde() throws InstantiationException, IllegalAccessException {
        ApplicationContext context = SpringContextUtils.getApplicationContextWithRetry().orElseThrow(() -> new JeecgBootException("无法获取ApplicationContext"));
        Environment env = context.getEnvironment();
        Class<?> entityClazz = this.getEntityClazz();
        // 获取obj是否存在表名字段
        TableName tableAn = entityClazz.getAnnotation(TableName.class);
        if (tableAn ==null || StringUtils.isBlank(tableAn.value())){
            throw new JeecgBootException("不存在 TableName注解，无指定的表名获取图层地址无法完成接下来的操作");
        }
        String tableName = tableAn.value();
        String urlValue = env.getProperty("zt.sdeUrl."+tableName);
        urlValue= urlValue.replace("/FeatureServer/0/applyEdits", "/MapServer/0/query");
        GeoJson geoJson = gisRestUtil.getGeoJson(urlValue);
        List<GeoJson.Feature> features = Optional.ofNullable(geoJson.getFeatures()).orElse(new ArrayList<>());


        Field[] fields = entityClazz .getDeclaredFields();
        Map<String,Field> fieldmMap = new HashMap<>();
        for (Field field : fields) {
            ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
            if (annotation==null){
                continue;
            }
            String sdeFieldName = annotation.value();
            fieldmMap.put(sdeFieldName,field);
        }

        List<T> dataList = new ArrayList<>();
        for (GeoJson.Feature feature : features) {
            T item = (T)entityClazz.newInstance();
            Map<String, Object> properties = feature.getProperties();
            if (properties !=null){
                for (String  sdeFieldName: properties.keySet()) {
                    // 实体类字段
                    Field field = fieldmMap.get(sdeFieldName);
                    if (null==field) {
                        continue;
                    }
                    ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
                    field.setAccessible(true);
                    // 值
                    Object value = properties.get(sdeFieldName);
                    if (annotation!=null && annotation.isId()){
                        value = null==value?null:value.toString();
                    }
                    //如果是Date类型，需转换
                    if (Date.class.equals(field.getType())) {
                        value = null==value?null:new Date(Long.parseLong(value.toString()));
                    }
                    field.set(item,value);
                }
            }
            dataList.add(item);
        }
        return dataList;
    }


    /**
     * 获取图层主键字段
     * @param clazz
     * @return
     */
    private static Field getFieldsWithAnnotation(Class<?> clazz) {
        // 获取实体类的所有字段
        Field[] fields = clazz.getDeclaredFields();
        // 遍历字段，检查是否带有指定注解
        for (Field field : fields) {
            ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
            if (annotation!=null && annotation.isId()){
                return field;
            }
        }
        throw new JeecgBootException("错误未找到 @ZtMapFieldMapping(value = \"OBJECTID\",isId = true)");
    }

    /**
     * 获取主键id
     * @param item
     * @return
     */
    private  String getIdBy(T item){
        String id =null;
        try {
            Field idField = item.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            id = (String)idField.get(item);
           return id;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 获取标记存储的 Feature 属性字符串
     * @param clazz
     * @return
     */
    protected Field getFeature(Class<T> clazz) {
        Field[] fields = clazz.getDeclaredFields();
        String value ="";
        for (Field field : fields) {
            ZtMapFeature annotation = field.getAnnotation(ZtMapFeature.class);
            if (annotation!=null){
                return field;
            }

        }
        throw new JeecgBootException("错误");
    }



}
