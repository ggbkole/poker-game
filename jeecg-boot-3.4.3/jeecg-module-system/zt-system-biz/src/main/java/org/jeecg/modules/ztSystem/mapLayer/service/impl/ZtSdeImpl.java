package org.jeecg.modules.ztSystem.mapLayer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.BiMap;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtGeometry;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtMapFeature;
import org.jeecg.modules.ztSystem.mapLayer.annotation.ZtMapFieldMapping;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapFeature;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;
import org.jeecg.modules.ztSystem.mapLayer.service.ZtSdeService;
import org.jeecg.modules.ztSystem.mapLayer.util.ZtSdeUtil;
import org.jeecg.modules.ztSystem.mapLayer.util.ZtSdeUtilHandel;
import org.jeecg.modules.ztSystem.mapLayer.vo.MapResult;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
public class ZtSdeImpl<T extends MapGeometry>  implements ZtSdeService {

    private ZtSdeUtil<T> sdeUtil;
    private Class<T> clazz;


    /**
     * 坐标系 对应的枚举类 SpatialReference
     */
    private Integer wkid;

    /**
     * 实体类名 映射 -> 图层字段名
     */
    private  BiMap<String, String> fieldMap;

    /**
     * 图层的主键
     */
    private String idName;

    public ZtSdeImpl(String url,Class<T> clazz,Class<?> beanClazz) {
        this.sdeUtil = new ZtSdeUtilHandel<>();
        this.sdeUtil.setUrl(url);
        this.clazz = clazz;

        // 添加坐标系
        ZtGeometry geometry = beanClazz.getAnnotation(ZtGeometry.class);
        if (geometry!=null){
            this.wkid = geometry.wkid();
        }


        // 根据实体类获取映射的所有字段
        Map<String,String> fieldMap = new HashMap<>();
        Field[] fields = beanClazz.getDeclaredFields();
        for (Field field : fields) {
            ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
            if (annotation==null){
                continue;
            }
            // 图层字段
            String mappingName = annotation.value();
            // 实体类字段
            String name = field.getName();
            fieldMap.put(name,mappingName);

            if (annotation.isId()){
                idName = annotation.value();
            }
        }
        this.fieldMap =  new BiMap<>(fieldMap);;
    }
    public ZtSdeImpl(String url,Class<T> clazz) {
        this.sdeUtil = new ZtSdeUtilHandel<>();
        this.sdeUtil.setUrl(url);
        this.clazz = clazz;
    }


    public ZtSdeUtil<T> getSdeUtil() {
        return this.sdeUtil;
    }

    @Override
    public String addFeature(Object obj) {
        MapFeature<T> feature = this.getMapFeature(obj,clazz);
        MapResult.Result result = this.sdeUtil.addFeature(feature);
        if (result == null || !result.getSuccess()){
            return "";
        }
        this.setMapKey(obj,result.getObjectId().toString());
        return result.getObjectId().toString();
    }

    @Override
    public CompletableFuture<Void> addFeatureAsync(Object obj, Consumer<String> callback) {
        return CompletableFuture.supplyAsync(()->{ return addFeature(obj); }).thenAccept(callback);
    }

    @Override
    public List<String> addFeatures(List<?> list) {
        List<MapFeature<T>> mapFeatures = this.getMapFeatures(list, clazz);
        List<MapResult.Result> results = this.sdeUtil.addFeatures(mapFeatures);
        List<String> ids = new ArrayList<>();
        for (int i = 0,len = list.size(); i <len; i++) {
            Object item = list.get(i);
            MapResult.Result result = results.get(i);
            if (result.getSuccess()){
                this.setMapKey(item,result.getObjectId().toString());
                ids.add(result.getObjectId().toString());
            }else {
                ids.add("");
            }
        }
        return ids;
    }

    @Override
    public CompletableFuture<Void> addFeaturesAsync(List<?> list, Consumer<List<String>> callback) {
        return CompletableFuture.supplyAsync(() -> addFeatures(list)).thenAccept(callback);
    }

    @Override
    public String updateFeature(Object obj) {
        MapFeature<T> feature = this.getMapFeature(obj,clazz);
        MapResult.Result result = this.sdeUtil.updateFeature(feature);
        if (result.getSuccess()){
            return result.getObjectId().toString();
        }
        return "";
    }

    @Override
    public CompletableFuture<Void> updateFeatureAsync(Object obj, Consumer<String> callback) {
        return CompletableFuture.supplyAsync(() -> updateFeature(obj)).thenAccept(callback);
    }

    @Override
    public List<String> updateFeatures(List<?> list) {
        List<MapFeature<T>> mapFeatures = this.getMapFeatures(list, clazz);
        List<MapResult.Result> results = this.sdeUtil.updateFeatures(mapFeatures);
        return results.stream().map(item -> item.getSuccess() ? item.getObjectId().toString() : "").collect(Collectors.toList());
    }

    @Override
    public CompletableFuture<Void> updateFeaturesAsync(List<?> list, Consumer<List<String>> callback) {
        return CompletableFuture.supplyAsync(() -> updateFeatures(list)).thenAccept(callback);
    }

    @Override
    public Boolean deleteById(String id) {
        MapResult.Result result = this.sdeUtil.deleteById(id);
        return result.getSuccess();
    }

    @Override
    public CompletableFuture<Void> deleteByIdAsync(String id, Consumer<Boolean> callback) {
        return CompletableFuture.supplyAsync(() -> deleteById(id)).thenAccept(callback);
    }

    @Override
    public List<Boolean> deleteByIds(List<String> ids) {
        List<MapResult.Result> results = this.sdeUtil.deleteByIds(ids);
        return results.stream().map(MapResult.Result::getSuccess).collect(Collectors.toList());
    }

    @Override
    public CompletableFuture<Void> deleteByIdsAsync(List<String> ids, Consumer<List<Boolean>> callback) {
        return CompletableFuture.supplyAsync(() -> deleteByIds(ids)).thenAccept(callback);
    }


// TODO===============================================  下方与子类共享的 protected方法  ====================================================================


    /**
     * 根据实体类获取属性 映射注解 转化为Map结构
     * @param obj 实体类
     * @return
     */
    protected Map<String, Object> getAttributesMap(Object obj){
        if (obj instanceof Map){
           return this.getAttributesByMap((Map<String,Object>)obj);
        }
        Field[] fields = obj.getClass().getDeclaredFields();
        Map<String, Object> originalMap = BeanUtil.beanToMap(obj);
        Map<String, Object> targetMap = new HashMap<>();
        for (Field field : fields) {
            ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
            if (annotation==null){
                continue;
            }
            String mappingName = annotation.value();
            String name = field.getName();
            Object value = originalMap.get(name);
            // 如果该字段被标记成 图层的主键id 则必须是数字类型
            if (annotation.isId() && value != null){
                value = Long.valueOf(value.toString());
            }

            targetMap.put(mappingName,value);
        }
        return targetMap;
    }

    /**
     * 根据map 如果实体类初始化是传递一个 实体类映射字段名的那可以map即可以用实体类的字段名作为键  也可以直接用图层的字段作为键
     * @param map
     * @return
     */
    private Map<String, Object> getAttributesByMap(Map<String,Object> map){
        // 未建立映射关系 直接放回直接用map 默认得是图层的字段map
        if (this.fieldMap==null || map==null || map.isEmpty()){
            return map;
        }
        // 图层的map
        Map<String,Object> layerMap = new HashMap<>();
        //建立 映射关系则都可以
        for (String key : map.keySet()) {
            String layerField = this.fieldMap.get(key);
            // 只要这个图层字段不是空 则证明这个就是图层字段
            if (StringUtils.isNotBlank(layerField)){
                layerMap.put(layerField,map.get(key));
            }else if ( StringUtils.isNotBlank(this.fieldMap.getKey(key))){
                layerMap.put(key,map.get(key));
            }
        }
        // 将标记为主键的值 变成数字类型
        Object idValue = layerMap.get(this.idName);
        if (idValue!=null && StringUtils.isNotBlank(idValue.toString())){
            idValue = Long.valueOf(idValue.toString());
            layerMap.put(this.idName,idValue);
        }

        return layerMap;
    }




    /**
     * 根据实体类获取属性 转化成对应T（点线面）类型的的MapFeature
     * @param obj  实体类列表
     * @param clazz 点线面 Geometry 类型
     * @return
     */
    protected MapFeature<T> getMapFeature(Object obj,Class<T> clazz) {
        MapFeature<T> feature = new MapFeature<>();
        Map<String, Object> attributesMap = this.getAttributesMap(obj);
        feature.setAttributes(attributesMap);
        String featureStr = this.getFeatureStr(obj);
        if (StringUtils.isNotBlank(featureStr)){
            T geometry = null;
            try {
                geometry = clazz.newInstance();
            } catch (InstantiationException | IllegalAccessException e) {
                throw new JeecgBootException("MapGeometry实例化失败");
            }
            geometry.setAttribute(featureStr);
            if (this.wkid!=null){
                MapGeometry.SpatialReference spatialReference = new MapGeometry.SpatialReference();
                spatialReference.setWkid(this.wkid);
                spatialReference.setLatestWkid(this.wkid);
                geometry.setSpatialReference(spatialReference);
            }
            feature.setGeometry(geometry);
        }
        return feature;
    }






    /**
     * 根据实体类列表 获取属性 转化成对应T（点线面）类型的的MapFeature 列表
     * @param list 实体类列表
     * @param clazz  点线面 Geometry 类型
     * @return
     */
    protected List<MapFeature<T>> getMapFeatures(List<?> list, Class<T> clazz) {
        list = Optional.ofNullable(list).orElse(new ArrayList<>());
        List<MapFeature<T>> featureList = new ArrayList<>();
        for (Object item : list) {
            MapFeature<T> feature = this.getMapFeature(item,clazz);
            featureList.add(feature);
        }
        return featureList;
    }

    /**
     * 将主键值 赋值给对应的obj 标记为主键的属性字段
     * @param obj 对象
     * @param value 值
     * @return
     */
    protected Boolean setMapKey(Object obj, Object value) {
        if (value ==null){
            return false;
        }
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            ZtMapFieldMapping annotation = field.getAnnotation(ZtMapFieldMapping.class);
            if (annotation==null || !annotation.isId()){
                continue;
            }
            field.setAccessible(true);
            try {
                field.set(obj,value);
            } catch (IllegalAccessException e) {
                throw new JeecgBootException("对象属性未找到映射的主键赋值");
            }finally {
                field.setAccessible(false);
            }
            return true;
        }
        return false;
    }


    /**
     * 获取标记存储的 Feature 属性字符串
     * @param obj
     * @return
     */
    protected String getFeatureStr(Object obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        String value ="";
        for (Field field : fields) {
            ZtMapFeature annotation = field.getAnnotation(ZtMapFeature.class);
            if (annotation==null){
                continue;
            }
            field.setAccessible(true);
            try {
                value = (String)field.get(obj);
            } catch (IllegalAccessException e) {
                throw new JeecgBootException("对象属性未找到映射的主键赋值");
            }finally {
                field.setAccessible(false);
            }
            break;
        }
        return value;
    }
}
