package org.jeecg.modules.ztSystem.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Component
public interface CommonBaseMapper extends BaseMapper<Object> {

    //                                                   三表联查

    /**
     * 根据左id查询 数据不分页
     * @param code  数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<K,V> List<Map<String, Object>> getListByLeftId(@Param("code") String code,
                                                        @Param("leftTable")String leftTable,
                                                        @Param("rightTable")String rightTable,
                                                        @Param("prefixName") String prefixName,
                                                        @Param("id")String id,
                                                        @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                                        @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2);

    /**
     * 根据多个左id查询 数据不分页
     * @param code  数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param ids 需要查询的多个id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<K,V> List<Map<String, Object>> getListByInLeftId(@Param("code") String code,
                                                          @Param("leftTable")String leftTable,
                                                          @Param("rightTable")String rightTable,
                                                          @Param("prefixName") String prefixName,
                                                          @Param("ids")List<String> ids,
                                                          @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                                          @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2);

    /**
     *
     * 根据左id 分页查询
     * @param page 分页构造器
     * @param code  数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,K,V> IPage<T> getPageListByLeftId(IPage<T> page,
                                             @Param("code") String code,
                                             @Param("leftTable")String leftTable,
                                             @Param("rightTable")String rightTable,
                                             @Param("prefixName") String prefixName,
                                             @Param("id")String id,
                                             @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                             @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2);

    /**
     *
     * 根据左ids 分页查询
     * @param page 分页构造器
     * @param code  数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param ids 需要查询的多个id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,K,V> IPage<T> getPageListByInLeftId(IPage<T> page,
                                               @Param("code") String code,
                                               @Param("leftTable")String leftTable,
                                               @Param("rightTable")String rightTable,
                                               @Param("prefixName") String prefixName,
                                               @Param("ids")List<String> ids,
                                               @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                               @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2);

    /**
     * 根据右id 查询
     * @param code 数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<V,K> List<Map<String, Object>> getListByRightId(@Param("code") String code,
                                                         @Param("leftTable")String leftTable,
                                                         @Param("rightTable")String rightTable,
                                                         @Param("prefixName") String prefixName,
                                                         @Param("id")String id,
                                                         @Param(Constants.WRAPPER) Wrapper<V> queryWrapper,
                                                         @Param(Constants.WRAPPER+"2") Wrapper<K> queryWrapper2);

    /**
     * 根据多个右id 不分页查询
     * @param code 数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param ids 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<V,K> List<Map<String, Object>> getListByInRightId(@Param("code") String code,
                                                           @Param("leftTable")String leftTable,
                                                           @Param("rightTable")String rightTable,
                                                           @Param("prefixName") String prefixName,
                                                           @Param("ids")List<String> ids,
                                                           @Param(Constants.WRAPPER) Wrapper<V> queryWrapper,
                                                           @Param(Constants.WRAPPER+"2") Wrapper<K> queryWrapper2);


    /**
     * 根据右id 分页查询
     * @param page 分页构造器
     * @param code 数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,V,K> IPage<T> getPageListByRightId( IPage<T> page,
                                               @Param("code") String code,
                                               @Param("leftTable")String leftTable,
                                               @Param("rightTable")String rightTable,
                                               @Param("prefixName") String prefixName,
                                               @Param("id")String id, @Param(Constants.WRAPPER) Wrapper<V> queryWrapper,
                                               @Param(Constants.WRAPPER+"2") Wrapper<K> queryWrapper2);


    /**
     * 根据多个右id 分页查询
     * @param page 分页构造器
     * @param code 数据的code
     * @param leftTable 左表名
     * @param rightTable 右表名
     * @param ids 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,V,K> IPage<T> getPageListByInRightId( IPage<T> page, @Param("code") String code,
                                                 @Param("leftTable")String leftTable,
                                                 @Param("rightTable")String rightTable,
                                                 @Param("prefixName") String prefixName,
                                                 @Param("ids")List<String> ids, @Param(Constants.WRAPPER) Wrapper<V> queryWrapper,
                                                 @Param(Constants.WRAPPER+"2") Wrapper<K> queryWrapper2);


    /**
     * 三表联查获取全部 数据和 字段  根据两个实体类的查询项构建查询
     * @param code
     * @param leftTable
     * @param rightTable
     * @param prefixName
     * @param queryWrapper
     * @param queryWrapper2
     * @return
     * @param <K>
     * @param <V>
     */
    public <K,V> List<Map<String, Object>> getList(@Param("code") String code,
                                        @Param("leftTable")String leftTable,
                                        @Param("rightTable")String rightTable,
                                        @Param("prefixName") String prefixName,
                                        @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                        @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2,
                                        @Param("rightWhere") String rightWhere);

    /**
     * 三表联查获取全部 数据和 字段  根据两个实体类的查询项构建查询分页
     * @param page
     * @param code
     * @param leftTable
     * @param rightTable
     * @param prefixName
     * @param queryWrapper
     * @param queryWrapper2
     * @return
     * @param <T>
     * @param <K>
     * @param <V>
     */
    public <T,K,V> IPage<T> getPageList(IPage<T> page,
                                        @Param("code") String code,
                                        @Param("leftTable")String leftTable,
                                        @Param("rightTable")String rightTable,
                                        @Param("prefixName") String prefixName,
                                        @Param(Constants.WRAPPER) Wrapper<K> queryWrapper,
                                        @Param(Constants.WRAPPER+"2") Wrapper<V> queryWrapper2,
                                        @Param("rightWhere") String rightWhere);


//                                                   上方 三表联查
//                                                   下方 两表查询的


    /**
     *
     * @param code
     * @param rightTable
     * @param id
     * @param queryWrapper
     * @return
     * @param <K>
     */
    public<K> List<Map<String, Object>> getRightListByLeftId(@Param("code") String code,
                                                          @Param("rightTable")String rightTable,
                                                          @Param("id")String id,
                                                          @Param(Constants.WRAPPER) Wrapper<K> queryWrapper);

    /**
     * 根据多个左id查询 数据不分页
     * @param code  数据的code
     * @param rightTable 右表名
     * @param ids 需要查询的多个id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<K> List<Map<String, Object>> getRightListByLeftIds(@Param("code") String code,
                                                            @Param("rightTable")String rightTable,
                                                            @Param("ids")List<String> ids,
                                                            @Param(Constants.WRAPPER) Wrapper<K> queryWrapper);

    /**
     *
     * 根据左id 分页查询
     * @param page 分页构造器
     * @param code  数据的code
     * @param rightTable 右表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,K> IPage<T> getRightPageListByLeftId(IPage<T> page,
                                               @Param("code") String code,
                                               @Param("rightTable")String rightTable,
                                               @Param("id")String id,
                                               @Param(Constants.WRAPPER) Wrapper<K> queryWrapper);

    /**
     *
     * 根据左ids 分页查询
     * @param page 分页构造器
     * @param code  数据的code
     * @param rightTable 右表名
     * @param ids 需要查询的多个id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,K> IPage<T> getRightPageListByLeftIds(IPage<T> page,
                                                 @Param("code") String code,
                                                 @Param("rightTable")String rightTable,
                                                 @Param("ids")List<String> ids,
                                                 @Param(Constants.WRAPPER) Wrapper<K> queryWrapper);

    /**
     * 根据右id 查询
     * @param code 数据的code
     * @param leftTable 左表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<V> List<Map<String, Object>> getLeftListByRightId(@Param("code") String code,
                                                           @Param("leftTable")String leftTable,
                                                           @Param("id")String id,
                                                           @Param(Constants.WRAPPER) Wrapper<V> queryWrapper);

    /**
     * 根据多个右id 不分页查询
     * @param code 数据的code
     * @param leftTable 左表名
     * @param ids 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<V> List<Map<String, Object>> getLeftListByRightIds(@Param("code") String code,
                                                             @Param("leftTable")String leftTable,
                                                             @Param("ids")List<String> ids,
                                                             @Param(Constants.WRAPPER) Wrapper<V> queryWrapper);


    /**
     * 根据右id 分页查询
     * @param page 分页构造器
     * @param code 数据的code
     * @param leftTable 左表名
     * @param id 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,V> IPage<T> getLeftPageListByRightId( IPage<T> page,
                                                    @Param("code") String code,
                                                    @Param("leftTable")String leftTable,
                                                    @Param("id")String id,
                                                    @Param(Constants.WRAPPER) Wrapper<V> queryWrapper);


    /**
     * 根据多个右id 分页查询
     * @param page 分页构造器
     * @param code 数据的code
     * @param leftTable 左表名
     * @param ids 需要查询id
     * @param queryWrapper 查询构造器
     * @return
     */
    public<T,V,K> IPage<T> getLeftPageListByRightIds( IPage<T> page,
                                                        @Param("code") String code,
                                                        @Param("leftTable")String leftTable,
                                                        @Param("ids")List<String> ids,
                                                        @Param(Constants.WRAPPER) Wrapper<V> queryWrapper);


}
