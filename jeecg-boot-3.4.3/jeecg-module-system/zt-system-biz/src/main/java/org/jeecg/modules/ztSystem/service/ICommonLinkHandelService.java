package org.jeecg.modules.ztSystem.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;
import org.jeecg.modules.ztSystem.service.impl.CommonLinkHandel;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 通用关联表 处理类接口
 * @author 13603
 */
public interface ICommonLinkHandelService<R,V,K> {


    /**
     * 查询所有数据
     * @param bean
     * @param leftWrapper
     * @param rightWrapper
     * @return
     * @param <T>
     */
    public<T> List<T> queryAllFieldList(Class<T> bean,QueryWrapper<V> leftWrapper,QueryWrapper<K> rightWrapper);
    public<T> IPage<T> queryAllFieldPageList(IPage<T> page,Class<T> bean,QueryWrapper<V> leftWrapper,QueryWrapper<K> rightWrapper);




    /**
     * 查询k 类型数据 根据id
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    public<T> List<T> queryKTargetListById(Class<T> bean,Consumer<R> fun,QueryWrapper<K> wrapper);

    public<T> IPage<T> queryKTargetPageListById(IPage<T> page,Class<T> bean,Consumer<R> fun,QueryWrapper<K> wrapper);

    /**
     * 查询V 类型数据 根据id
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    public<T> List<T> queryVTargetListById(Class<T> bean,Consumer<R> fun,QueryWrapper<V> wrapper);

    public<T> IPage<T> queryVTargetPageListById(IPage<T> page,Class<T> bean,Consumer<R> fun,QueryWrapper<V> wrapper);


    /**
     * 根据id查询 数据 没有构造条件
     * @param bean 返回的实体类类型
     * @param fun 设置id
     * @return
     * @param <T>
     */
    public<T> List<T> queryAllFieldListById(Class<T> bean,Consumer<R> fun);


    /**
     * 分页查询
     * @param page
     * @param bean
     * @param fun
     * @return
     * @param <T>
     */
    public<T> IPage<T> queryAllFieldPageListById(IPage<T> page,Class<T> bean, Consumer<R> fun);



    /**
     * 根据id查询 数据  可以带QueryWrapper构造条件
     * @param bean 返回的实体类类型
     * @param fun  设置查询id的查询条件
     * @param leftWrapper 设置对应的QueryWrapper构造条件
     * @param rightWrapper 设置对应的QueryWrapper构造条件
     * @return
     * @param <T>
     */
    public<T> List<T> queryAllFieldListById(Class<T> bean,Consumer<R> fun,QueryWrapper<K> leftWrapper,QueryWrapper<V> rightWrapper);

    /**
     * 分页查询
     * @param page
     * @param bean
     * @param fun
     * @param leftWrapper
     * @param rightWrapper
     * @return
     * @param <T>
     */
    public<T> IPage<T> queryAllFieldPageListById(IPage<T> page,Class<T> bean, Consumer<R> fun, QueryWrapper<K> leftWrapper, QueryWrapper<V> rightWrapper);


    /**
     * 获取目标ids 根据具体条件
     * @param fun
     * @return
     */
    public List<String> queryTargetIdsById(Consumer<R> fun);


    /**
     * 根据id查询一条数据 没有构造条件
     * @param bean 返回的实体类类型
     * @param fun 设置id
     * @return
     * @param <T>
     */
    public<T> T queryOne(Class<T> bean,Consumer<R> fun);


    /**
     * 保存 或者 更新一个实体类型
     * @param entity
     * @return
     * @param <T>
     */
    public <T> Boolean saveOrUpdateObj(T entity);


    /**
     * 保存 或者 更新  或者删除 一个实体类型
     * @param entity
     * @return
     * @param <T>
     */
    public <T> Boolean saveOrUpdateOrDeleteObj(T entity);


    /**
     * 保存 或者 更新  或者删除 一个实体类型   只有fun 执行成功返回true 才执行
     * @param fun
     * @param entity
     * @return
     * @param <T>
     */
    public <T> Boolean saveOrUpdateOrDeleteObj(Supplier<Boolean> fun , T entity);


    /***
     * 批量保存 实体数据
     * @param list
     * @return
     * @param <T>
     */
    public <T> Boolean batchSaveObj(List<T> list);

    /**
     * 删除关联表数据
     * @param fun
     * @return
     */
    public Boolean delete(Consumer<R> fun);

    /**
     * 删除该关联表名 下的所有关联数据
     * @param tableName 用表名检查id 映射在左id 还是右id  然后根据id 删除
     * @param id 根据id 删除
     * @return
     */
    public Boolean deleteByTableName(String tableName,String id);

    /**
     * 根据表名 修复数据 删除关联表已经不存在的数据 或者 约束条件冲突的情况
     * @param tableName
     * @return
     */
    public Boolean deleteByTableName(String tableName);

    /**
     * 检查表名是否存在
     * @param tableName
     * @return
     */
    public Boolean checkTableNameExist(String tableName);
}
