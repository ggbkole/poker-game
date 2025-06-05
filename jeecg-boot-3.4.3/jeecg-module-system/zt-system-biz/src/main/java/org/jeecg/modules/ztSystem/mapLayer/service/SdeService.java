package org.jeecg.modules.ztSystem.mapLayer.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author 13603
 */
public interface SdeService<T> extends IService<T> {

    /**
     * 增加一个数据
     * @param entity
     * @return
     */
    public boolean sdeSave(T entity);

    /**
     * 批量添加
     * @param list
     * @return
     */
    public boolean sdeSaveBatch(List<T> list);



    /**
     * 修改数据
     * @param entity
     * @return
     */
    public boolean sdeUpdateById(T entity);


    /**
     *  批量修改数据
     * @param list
     * @return
     */
    public boolean sdeUpdateBatchById(List<T> list);



    /**
     * 删除一个数据
     * @param id
     * @return
     */
    public boolean sdeRemoveById(String id);


    /**
     * 删除一个数据
     * @param item
     * @return
     */
    public boolean sdeRemoveById(T item);



    /**
     * 批量删除
     * @param list
     * @return
     */
    public boolean sdeRemoveBatchByIds(List<String> list);


    /**
     * 获取sde 图层的全部数据
     * @return
     * @throws InstantiationException
     * @throws IllegalAccessException
     */
    public List<T> listBySde() throws InstantiationException, IllegalAccessException;

}
