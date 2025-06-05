package org.jeecg.modules.ztSystem.mapLayer.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * 点类型 操作类
 * @author 13603
 */
public interface ZtSdeService {

    /**
     * 添加一个元素根据 实体类
     * @param obj
     * @return
     */
    public String addFeature(Object obj);


    /**
     * 异步添加一个元素 实体类
     * @param obj
     * @param callback 回调方法
     * @return
     */
    public CompletableFuture<Void> addFeatureAsync(Object obj, Consumer<String> callback);


    /**
     * 添加多个元素根据 实体类列表
     * @param list
     * @return
     */
    public List<String> addFeatures(List<?> list);

    /**
     * 添加多个元素根据 异步执行
     * @param list 填加的列表
     * @param callback 回调函数
     * @return
     */
    public CompletableFuture<Void> addFeaturesAsync(List<?> list,Consumer<List<String>> callback);



    /**
     * 更新一个元素根据 实体类
     * @param obj
     * @return
     */
    public String updateFeature(Object obj);

    /**
     * 异步更新一个元素根据 实体类
     * @param obj 实体
     * @param callback 回调函数
     * @return
     */
    public CompletableFuture<Void> updateFeatureAsync(Object obj, Consumer<String> callback);

    /**
     * 更新多个元素根据 根据实体类列表
     * @param list
     * @return
     */
    public List<String> updateFeatures(List<?> list);

    /**
     * 异步更新多个元素根据 根据实体类列表
     * @param list 列表
     * @param callback 回调函数
     * @return
     */
    public CompletableFuture<Void> updateFeaturesAsync(List<?> list,Consumer<List<String>> callback);


    /**
     * 删除一个点
     * @param id
     * @return
     */
    public Boolean deleteById(String id);


    /**
     * 异步删除一个条数据
     * @param id  数据id
     * @param callback  回调函数
     * @return
     */
    public CompletableFuture<Void> deleteByIdAsync(String id, Consumer<Boolean> callback);

    /**
     * 批量删除数据
     * @param ids
     * @return
     */
    public List<Boolean> deleteByIds(List<String> ids);

    /**
     * 异步 批量删除数据
     * @param ids 数据列表
     * @param callback 回调函数
     * @return
     */
    public CompletableFuture<Void> deleteByIdsAsync(List<String> ids, Consumer<List<Boolean>> callback);


}
