package org.jeecg.modules.ztSystem.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.implementation.bytecode.Throw;
import org.apache.commons.lang3.StringUtils;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.aspect.annotation.comLink.*;
import org.jeecg.modules.enums.ComLinkEnum;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;
import org.jeecg.modules.ztSystem.mapper.CommonBaseMapper;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Slf4j
public class CommonLinkHandel<R,V,K> implements ICommonLinkHandelService<R,V,K> {

    /**
     * 静态内部类
     */
    private static class TableField{
        // 表名
        private String tableName;
        // 字段名
        private String fieldName;

        // 字段名的前缀名
        private String prefixName;
        private Class<?> type;
    }

    private final CommonBaseMapper commonBaseMapper;

    private final TableField left = new TableField();
    private final TableField right = new TableField();

    /**
     * 分类code
     */
    private final String code;

    /**
     * 表名映射 key(自定义实体类 名) => value (sys_common_link实体类 名)
     */
    private final Map<String,String> otherFieldMapping = new HashMap<>();

    /**
     * sys_common_link 的左id 属性名
     */
    private static final String LEFT_NAME = "leftId";
    /**
     * sys_common_link 的右id 属性名
     */
    private static final String RIGHT_NAME = "rightId";
    /**
     * sys_common_link 的code 属性名
     */
    private static final String CODE = "code";


    private static final String SAVE = "save";
    private static final String DELETE = "delete";
    private static final String UPDATE = "update";

    /**
     * 自定义实体类的class
     */
    private  final Class<R> targetClazz;

    /**
     * 底层业务逻辑 实现
     */
    private final ISysCommonLinkService sysCommonLinkService;


    /**
     * 构造函数
     * @param clazz
     * @param sysCommonLinkService
     */
    public CommonLinkHandel(Class<R> clazz, Class<V> leftClazz, Class<K> rightClazz, ISysCommonLinkService sysCommonLinkService, CommonBaseMapper  commonBaseMapper) {
        this.commonBaseMapper = commonBaseMapper;
        this.sysCommonLinkService = sysCommonLinkService;
        this.targetClazz = clazz;
        if (!clazz.isAnnotationPresent(ZtLinkCode.class)){
            throw new JeecgBootException("请检查对应实体类是否标注@ZtLinkCode注解：并且有对应的值");
        }
        ZtLinkCode annotation = clazz.getAnnotation(ZtLinkCode.class);
        String linkCode = annotation.value().getValue();
        if (!ComLinkEnum.checkValueExist(linkCode)){
            throw new JeecgBootException("请检查对应实体类标注@ZtLinkCode注解的值是否存在于 ComLinkEnum 枚举类中存在");
        }
        this.code = linkCode;
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            ZtLinkLeftId leftId = field.getAnnotation(ZtLinkLeftId.class);
            if (leftId !=null ){
                if (StringUtils.isNotBlank(leftId.tableName())){
                    this.left.tableName = leftId.tableName();
                }else {
                    this.left.tableName = leftClazz.getAnnotation(TableName.class).value();
                }
                this.left.type=leftId.type();
                this.left.fieldName = field.getName();

                this.left.prefixName = leftId.prefixName();
                continue;
            }
            ZtLinkRightId rightId = field.getAnnotation(ZtLinkRightId.class);
            if (rightId !=null ){
                if (StringUtils.isNotBlank( rightId.tableName())){
                    this.right.tableName  =  rightId.tableName();
                }else {
                    this.right.tableName  = rightClazz.getAnnotation(TableName.class).value();
                }
                this.right.type=rightId.type();
                this.right.fieldName = field.getName();
                this.right.prefixName = rightId.prefixName();
                continue;
            }
            ZtFieldMapping fieldMapping = field.getAnnotation(ZtFieldMapping.class);
            if (fieldMapping!=null){
                String fieldName = fieldMapping.value();
                String name = field.getName();
                this.otherFieldMapping.put(name,fieldName);
            }
        }
        if (StringUtils.isBlank(this.left.tableName) || StringUtils.isBlank(this.left.fieldName)  || StringUtils.isBlank(this.right.tableName)   || StringUtils.isBlank(this.right.fieldName)  ){
            throw new JeecgBootException("错误请检查对应实体类标注@ZtLinkLeftId,@ZtLinkRightId注解");
        }
        if (  !typeEquals(this.left.type)  || !typeEquals(this.right.type)    ){
            throw new JeecgBootException("请检查 @ZtLinkRightId( type = ) 数据类型 是否 LinkOne.class or LinkMany.class");
        }

    }

    /**
     * 判断是否标记了 类型限制
     * @param clazz
     * @return
     */
    private boolean typeEquals(Class<?> clazz){
        if (LinkOne.class.equals(clazz)){
            return true;
        }
        if (LinkMany.class.equals(clazz)){
            return true;
        }
        return false;
    }

    /**
     * 获取当前关联表的类型 1-1 1-n n-1 n-n
     * @return
     */
    private String getType(){
        String leftType="n";
        String rightType="n";
        if (LinkOne.class.equals(this.left.type)){
            leftType="1";
        }
        if (LinkOne.class.equals(this.right.type)){
            rightType="1";
        }
        return leftType+"-"+rightType;
    }


    /**
     * 得到查询实体
     * @return
     */
    private R getQuery(){
        try{
            return this.targetClazz.newInstance();
        }catch (Exception e){
            throw new JeecgBootException("得到查询实体：异常");
        }
    }


    /**
     * 通过实体类查询数据
     * @param bean
     * @return
     * @param <T>
     */
    private <T> List<T> queryAllFieldListById(SysCommonLink sysCommonLink, Class<T> bean, QueryWrapper<K> queryWrapper,QueryWrapper<V> queryWrapper2) {
        List<Map<String, Object>> mapList = new ArrayList<>();
        if (StringUtils.isNotBlank(sysCommonLink.getLeftId())){
            if ( !sysCommonLink.getLeftId().contains(",") ){
                // 不包含逗号 还不是空 就是一条
                mapList = this.commonBaseMapper.getListByLeftId(this.code, this.left.tableName, this.right.tableName,this.left.prefixName, sysCommonLink.getLeftId(), queryWrapper,queryWrapper2);
            }else {
                // 查询多条的情况
                List<String> ids = Arrays.asList(sysCommonLink.getLeftId().split(","));
                mapList = this.commonBaseMapper.getListByInLeftId(this.code, this.left.tableName, this.right.tableName,this.left.prefixName ,ids, queryWrapper,queryWrapper2);
            }

        }else if (StringUtils.isNotBlank(sysCommonLink.getRightId())){
            if ( !sysCommonLink.getRightId().contains(",") ){
                mapList = this.commonBaseMapper.getListByRightId(this.code, this.left.tableName, this.right.tableName,this.right.prefixName, sysCommonLink.getRightId(), queryWrapper2,queryWrapper);
            }else {
                List<String> ids = Arrays.asList(sysCommonLink.getRightId().split(","));
                mapList = this.commonBaseMapper.getListByInRightId(this.code, this.left.tableName, this.right.tableName,this.right.prefixName, ids, queryWrapper2,queryWrapper);
            }
        }else {
            // 抛出异常
            throw new JeecgBootException("查询条件异常");
        }
        List<T> resultList = this.listMapConvertListBean(mapList,bean);
        return resultList;
    }


    /**
     * 通过实体类查询数据
     * @param bean
     * @return
     * @param <T>
     */
    private<T> IPage<T> queryAllFieldPageListById(IPage<T> page,SysCommonLink sysCommonLink, Class<T> bean, QueryWrapper<K> queryWrapper, QueryWrapper<V> queryWrapper2) {

        IPage<T> mapPage = null;
        if (StringUtils.isNotBlank(sysCommonLink.getLeftId())){
            if ( !sysCommonLink.getLeftId().contains(",") ){
                // 不包含逗号 还不是空 就是一条
                mapPage = this.commonBaseMapper.getPageListByLeftId(page,this.code, this.left.tableName, this.right.tableName,this.left.prefixName, sysCommonLink.getLeftId(), queryWrapper,queryWrapper2);
            }else {
                // 查询多条的情况
                List<String> ids = Arrays.asList(sysCommonLink.getLeftId().split(","));
                mapPage = this.commonBaseMapper.getPageListByInLeftId(page,this.code, this.left.tableName, this.right.tableName,this.left.prefixName, ids, queryWrapper,queryWrapper2);
            }

        }else if (StringUtils.isNotBlank(sysCommonLink.getRightId())){
            if ( !sysCommonLink.getRightId().contains(",") ){
                mapPage = this.commonBaseMapper.getPageListByRightId(page,this.code, this.left.tableName, this.right.tableName,this.right.prefixName, sysCommonLink.getRightId(), queryWrapper2,queryWrapper);
            }else {
                List<String> ids = Arrays.asList(sysCommonLink.getRightId().split(","));
                mapPage = this.commonBaseMapper.getPageListByInRightId(page,this.code, this.left.tableName, this.right.tableName,this.right.prefixName, ids, queryWrapper2,queryWrapper);
            }
        }else {
            // 抛出异常
            throw new JeecgBootException("查询条件异常");
        }
        List<T> resultList = this.listTConvertListBean(mapPage.getRecords(), bean);
        mapPage.setRecords(resultList);
        return mapPage;
    }

    /**
     * list T 转化成 list bean
     * @param mapList
     * @param bean
     * @return
     * @param <T>
     */
    private<T> List<T> listTConvertListBean(List<T> mapList,Class<T> bean){
        Map<String, String> otherMap = this.otherFieldMapping;
        mapList = Optional.ofNullable(mapList).orElse(new ArrayList<>());
        List<T> resultList = mapList.stream().map(item -> {
            Map<String,Object> mapItem = (HashMap<String,Object>)item;
            for (String tageName : otherMap.keySet()) {
                String otherName = otherMap.get(tageName);
                mapItem.put(tageName,mapItem.get(otherName));
            }
            return BeanUtil.toBean(mapItem, bean);
        }).collect(Collectors.toList());
        return resultList;
    }

    /**
     * list Map 转化成 list bean
     * @param mapList
     * @param bean
     * @return
     * @param <T>
     */
    private<T> List<T> listMapConvertListBean(List<Map<String,Object>> mapList,Class<T> bean){
        Map<String, String> otherMap = this.otherFieldMapping;
        mapList = Optional.ofNullable(mapList).orElse(new ArrayList<>());
        List<T> resultList = mapList.stream().map(mapItem -> {
            for (String tageName : otherMap.keySet()) {
                String otherName = otherMap.get(tageName);
                mapItem.put(tageName,mapItem.get(otherName));
            }
            return BeanUtil.toBean(mapItem, bean);
        }).collect(Collectors.toList());
        return resultList;
    }


    /**
     * 给ent实体类的 该字段field属性 赋值value
     * @param field 属性名
     * @param ent  实体
     * @param value 值
     * @throws IllegalAccessException
     */
    private void setFieldValue(Field field,Object ent,Object value) throws IllegalAccessException {
        field.setAccessible(true);
        field.set(ent,value);
    }

    /**
     * 获取ent实体类的 该字段field属性 的值
     * @param field 属性名
     * @param ent 实体
     * @return
     * @throws IllegalAccessException
     */
    private Object getFieldValue(Field field,Object ent)throws IllegalAccessException{
        field.setAccessible(true);
       return field.get(ent);
    }

    /**
     * 根据映射的实体对象获取SysCommonLink
     * @param entity
     * @return
     */
    private<T> SysCommonLink getSysCommonLinkByMappingObj(T entity){
        SysCommonLink sysCommonLink = new SysCommonLink();
        try {
            Class<?> linkClazz = sysCommonLink.getClass();
            Class<?> entityClazz = entity.getClass();
            // 设置code
            this.setFieldValue(linkClazz.getDeclaredField(CODE),sysCommonLink,this.code);

            // 设置左id
            Object leftValue = this.getFieldValue(entityClazz.getDeclaredField(this.left.fieldName),entity);
            this.setFieldValue(linkClazz.getDeclaredField(LEFT_NAME),sysCommonLink,leftValue);

            // 设置右id
            Object rightValue = this.getFieldValue(entityClazz.getDeclaredField(this.right.fieldName),entity);
            this.setFieldValue(linkClazz.getDeclaredField(RIGHT_NAME),sysCommonLink,rightValue);

            // 设置剩余的字段
            Map<String, String> otherFieldMap = this.otherFieldMapping;
            for (String name : otherFieldMap.keySet()) {
                String linkName = otherFieldMap.get(name);
                Object tempValue = this.getFieldValue(entityClazz.getDeclaredField(name),entity);
                this.setFieldValue(linkClazz.getDeclaredField(linkName),sysCommonLink,tempValue);
            }
        }catch (Exception e){
            throw new JeecgBootException("保存映射异常，请检查");
        }
        return sysCommonLink;
    }

    /**
     * 判断当前的操作类型 根据
     * @return
     */
    private String checkHandelType(SysCommonLink newLink , SysCommonLink oldLink){
        String type = this.getType();
        String handelType = "";
        if(StringUtils.isBlank(oldLink.getId())){
            handelType= SAVE;
        }else if (StringUtils.isNotBlank(newLink.getLeftId()) && StringUtils.isNotBlank(newLink.getRightId())){
            return UPDATE;
        }
        switch (type) {
            case "1-1":
                if (SAVE.equals(handelType)){
                    // 判断是否都在 左右id 是否都不存在数据库 如果有一个存在 保存报错
                    SysCommonLink leftOne = sysCommonLinkService.getOneByLeftIdAndCode(newLink.getLeftId(), this.code);
                    if (leftOne!=null){
                        oldLink.setId(leftOne.getId());
                        log.info("1对1关联关系已存在,该语句变成更新语句");
                        return UPDATE;
//                        throw new JeecgBootException("1对多关联关系已存在");
                    }
                    SysCommonLink rightOne = sysCommonLinkService.getOneByRightIdAndCode(newLink.getRightId(), this.code);
                    if (rightOne!=null){
                        oldLink.setId(rightOne.getId());
                        log.info("1对1关联关系已存在,该语句变成更新语句");
                        return UPDATE;
//                        throw new JeecgBootException("1对多关联关系已存在");
                    }
                    // 不存在 返回save
                    return SAVE;
                }
                return DELETE;
            case "1-n":  // 一个左id 只能被 一个右id持有  一个右id可以持有不用的左id
                if (SAVE.equals(handelType)){
                    // 判断是否都在 右id 是否都存在数据库 如果存在 保存报错
                    SysCommonLink one = sysCommonLinkService.getOneByLeftIdAndCode(newLink.getLeftId(), this.code);
                    if (one!=null){
                        oldLink.setId(one.getId());
                        log.info("1对多关联关系已存在,该语句变成更新语句");
                        return UPDATE;
//                        throw new JeecgBootException("1对多关联关系已存在");
                    }
                    // 不存在 返回save
                    return SAVE;
                }
                // 如果在数据库中有 并且右id空 就是删除
                if (StringUtils.isBlank(newLink.getRightId())){
                    return DELETE;
                }
                throw new JeecgBootException("得到插入类型错误");
            case "n-1":
                if (SAVE.equals(handelType)){
                    // 判断是否都在 左id 是否都存在数据库 如果存在 保存报错
                    SysCommonLink rightOne = sysCommonLinkService.getOneByRightIdAndCode(newLink.getRightId(), this.code);
                    if (rightOne!=null){
                        oldLink.setId(rightOne.getId());
                        log.info("1对1关联关系已存在,该语句变成更新语句");
                        return UPDATE;
//                        throw new JeecgBootException("多对1关联关系已存在");
                    }

                    // 不存在 返回save
                    return SAVE;
                }
                // 如果在数据库中有 并且左id空 就是删除
                if (StringUtils.isBlank(newLink.getLeftId())){
                    return DELETE;
                }
                throw new JeecgBootException("得到插入类型错误");
            default:
                if (SAVE.equals(handelType)){
                    return SAVE;
                }
                throw new JeecgBootException("得到插入类型错误 多对多 不能删除");
        }
    }

    /**
     * 根据数据查询
     * @param fun
     * @param bean
     * @return
     * @param <T>
     * @throws Throwable
     */
    @Override
    public<T> List<T> queryAllFieldListById(Class<T> bean,Consumer<R> fun,QueryWrapper<K> leftWrapper,QueryWrapper<V> rightWrapper) {
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        QueryWrapper<K> kQueryWrapper= new QueryWrapper<>();
        QueryWrapper<V> vQueryWrapper= new QueryWrapper<>();
        if (leftWrapper!=null){
            kQueryWrapper  = leftWrapper;
        }
        if (rightWrapper!=null){
            vQueryWrapper  = rightWrapper;
        }
        return this.queryAllFieldListById(sysCommonLink,bean,kQueryWrapper,vQueryWrapper);
    }

    @Override
    public <T> List<T> queryAllFieldList(Class<T> bean, QueryWrapper<V> leftWrapper, QueryWrapper<K> rightWrapper) {
        String sqlSegment = rightWrapper.getSqlSegment();
        StringBuilder rightWhereBuilder = new StringBuilder();
        String rightWhere = "";
        if (StringUtils.isNotBlank(sqlSegment)){
            sqlSegment= sqlSegment.substring(1, sqlSegment.length() - 1);
            List<String> and = Arrays.asList(sqlSegment.split("and"));
            for (String item : and) {
                rightWhereBuilder.append(" r.").append(item);
            }
            // ew 替换成ew2
            rightWhere = "("+rightWhereBuilder.toString().replaceAll("ew","ew2")+")";
        }
        List<Map<String, Object>> mapList = this.commonBaseMapper.getList(this.code,this.left.tableName,this.right.tableName,this.right.prefixName,leftWrapper,rightWrapper,rightWhere);
        mapList = Optional.ofNullable(mapList).orElse(new ArrayList<>());
        return this.listMapConvertListBean(mapList,bean);
    }

    @Override
    public <T> IPage<T> queryAllFieldPageList(IPage<T> page, Class<T> bean, QueryWrapper<V> leftWrapper, QueryWrapper<K> rightWrapper) {
        String sqlSegment = rightWrapper.getSqlSegment();
        StringBuilder rightWhereBuilder = new StringBuilder();
        String rightWhere = "";
        if (StringUtils.isNotBlank(sqlSegment)){
            sqlSegment= sqlSegment.substring(1, sqlSegment.length() - 1);
            List<String> and = Arrays.asList(sqlSegment.split("and"));
            for (String item : and) {
                rightWhereBuilder.append(" r.").append(item);
            }
            // ew 替换成ew2
            rightWhere = "("+rightWhereBuilder.toString().replaceAll("ew","ew2")+")";
        }


        IPage<T> mapPage = this.commonBaseMapper.getPageList(page,this.code,this.left.tableName,this.right.tableName,this.right.prefixName,leftWrapper,rightWrapper,rightWhere);
        List<T> resultList = this.listTConvertListBean(mapPage.getRecords(), bean);
        mapPage.setRecords(resultList);
        return mapPage;
    }

    /**
     * 查询K 类型数据 根据id查询 不分页
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    @Override
    public <T> List<T> queryKTargetListById(Class<T> bean, Consumer<R> fun, QueryWrapper<K> wrapper) {
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        String id = sysCommonLink.getLeftId();
        if (StringUtils.isBlank(id)){
            throw new JeecgBootException("查询参数错误");
        }
        List<Map<String, Object>> mapList =null;
        if (wrapper == null){
            wrapper =  new QueryWrapper<>();
        }
        if (id.contains(",")){
            List<String> ids = Arrays.asList(id.split(","));
            mapList = this.commonBaseMapper.getRightListByLeftIds(this.code, this.right.tableName,ids, wrapper);
        }else {
            mapList  = this.commonBaseMapper.getRightListByLeftId(this.code, this.right.tableName,id, wrapper);
        }
        return this.listMapConvertListBean(mapList,bean);
    }


    /**
     * 查询K 类型数据 根据id查询 分页
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    @Override
    public <T> IPage<T> queryKTargetPageListById(IPage<T> page, Class<T> bean, Consumer<R> fun, QueryWrapper<K> wrapper) {
        IPage<T> mapPage = null;
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        String id = sysCommonLink.getLeftId();
        if (StringUtils.isBlank(id)){
            throw new JeecgBootException("查询参数错误");
        }
        if (wrapper == null){
            wrapper =  new QueryWrapper<>();
        }
        if (id.contains(",")){
            List<String> ids = Arrays.asList(id.split(","));
            mapPage = this.commonBaseMapper.getRightPageListByLeftIds(page,this.code, this.right.tableName,ids, wrapper);
        }else {
            mapPage  = this.commonBaseMapper.getRightPageListByLeftId(page,this.code, this.right.tableName,id, wrapper);
        }
        List<T> mapList = mapPage.getRecords();
        mapList = this.listTConvertListBean(mapList,bean);
        mapPage.setRecords(mapList);
        return mapPage;
    }

    /**
     * 查询V 类型数据 根据id查询 不分页
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    @Override
    public <T> List<T> queryVTargetListById(Class<T> bean, Consumer<R> fun, QueryWrapper<V> wrapper) {
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        String id = sysCommonLink.getRightId();
        if (StringUtils.isBlank(id)){
            throw new JeecgBootException("查询参数错误");
        }
        if (wrapper == null){
            wrapper =  new QueryWrapper<>();
        }
        List<Map<String, Object>> mapList =null;
        if (id.contains(",")){
            List<String> ids = Arrays.asList(id.split(","));
            mapList = this.commonBaseMapper.getLeftListByRightIds(this.code, this.left.tableName, ids, wrapper);
        }else {
            mapList  = this.commonBaseMapper.getLeftListByRightId(this.code, this.left.tableName, id, wrapper);
        }
        return this.listMapConvertListBean(mapList,bean);
    }


    /**
     * 查询V 类型数据 根据id查询 分页
     * @param bean
     * @param fun
     * @param wrapper
     * @return
     * @param <T>
     */
    @Override
    public <T> IPage<T> queryVTargetPageListById(IPage<T> page, Class<T> bean, Consumer<R> fun, QueryWrapper<V> wrapper) {
        IPage<T> mapPage = null;
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        String id = sysCommonLink.getRightId();
        if (StringUtils.isBlank(id)){
            throw new JeecgBootException("查询参数错误");
        }
        if (wrapper == null){
            wrapper =  new QueryWrapper<>();
        }

        if (id.contains(",")){
            List<String> ids = Arrays.asList(id.split(","));
            mapPage = this.commonBaseMapper.getLeftPageListByRightIds(page,this.code, this.left.tableName, ids, wrapper);
        }else {
            mapPage  = this.commonBaseMapper.getLeftPageListByRightId(page,this.code, this.left.tableName, id, wrapper);
        }
        List<T> mapList = mapPage.getRecords();
        mapList = this.listTConvertListBean(mapList,bean);
        mapPage.setRecords(mapList);
        return mapPage;
    }


    /**
     * 获取目标ids 根据具体条件
     * @param fun
     * @return
     */
    @Override
    public List<String> queryTargetIdsById(Consumer<R> fun) {
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        if (StringUtils.isNotBlank(sysCommonLink.getLeftId())){
            return sysCommonLinkService.getRightIdListByLeftId(sysCommonLink.getLeftId(), this.code);
        }else if (StringUtils.isNotBlank(sysCommonLink.getRightId())){
            return sysCommonLinkService.getLeftIdListByRightId(sysCommonLink.getRightId(),this.code);
        }
        throw new JeecgBootException("请传递需查询的id");
    }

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
    @Override
    public<T> IPage<T> queryAllFieldPageListById(IPage<T> page, Class<T> bean, Consumer<R> fun, QueryWrapper<K> leftWrapper, QueryWrapper<V> rightWrapper) {
        R query = this.getQuery();
        fun.accept(query);
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(query);
        QueryWrapper<K> kQueryWrapper= new QueryWrapper<>();
        QueryWrapper<V> vQueryWrapper= new QueryWrapper<>();
        if (leftWrapper!=null){
            kQueryWrapper  = leftWrapper;
        }
        if (rightWrapper!=null){
            vQueryWrapper  = rightWrapper;
        }
        return this.queryAllFieldPageListById(page, sysCommonLink, bean, kQueryWrapper, vQueryWrapper);
    }

    /**
     * 分页查询 无构造条件
     * @param page
     * @param bean
     * @param fun
     * @return
     * @param <T>
     */
    @Override
    public <T> IPage<T> queryAllFieldPageListById(IPage<T> page, Class<T> bean, Consumer<R> fun) {
        return this.queryAllFieldPageListById(page,bean,fun,null,null);
    }

    /**
     * 根据数据查询
     * @param bean
     * @param fun
     * @return
     * @param <T>
     */
    public<T> List<T> queryAllFieldListById(Class<T> bean,Consumer<R> fun){
       return this.queryAllFieldListById(bean,fun,null,null);
    }

    /**
     * 查询一条数据
     * @param bean
     * @param fun
     * @return
     * @param <T>
     */
    @Override
    public <T> T queryOne(Class<T> bean,Consumer<R> fun) {
        List<T> ts = this.queryAllFieldListById(bean,fun,null,null);
        if (ts!=null && ts.size()==1){
           return ts.get(0);
        }
        if (ts!=null && ts.size()>1 ){
            throw new JeecgBootException("查询结果大于1");
        }
        return null;
    }

    /**
     * 保存一个实体类型
     * TODO 可完善精简
     * @param entity
     * @return
     * @param <T>
     */
    @Override
    public <T> Boolean saveOrUpdateObj(T entity) {
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(entity);
        SysCommonLink link = sysCommonLinkService.getOneBySysCommonLink(sysCommonLink);
        if (link==null){
            link = new SysCommonLink();
        }
        String handelType = this.checkHandelType(sysCommonLink, link);
        if (SAVE.equals(handelType)){
            return sysCommonLinkService.save(sysCommonLink);
        }else if (UPDATE.equals(handelType)){
            sysCommonLink.setId(link.getId());
            return sysCommonLinkService.updateById(sysCommonLink);
        }
        return false;
    }

    @Override
    public <T> Boolean saveOrUpdateOrDeleteObj(T entity) {
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(entity);
        SysCommonLink link = sysCommonLinkService.getOneBySysCommonLink(sysCommonLink);
        if (link==null){
            link = new SysCommonLink();
        }
        String handelType = this.checkHandelType(sysCommonLink, link);
        if (SAVE.equals(handelType)){
            return sysCommonLinkService.save(sysCommonLink);
        }else if (UPDATE.equals(handelType)){
            sysCommonLink.setId(link.getId());
            return sysCommonLinkService.updateById(sysCommonLink);
        }else {
            return sysCommonLinkService.removeById(link.getId());
        }
    }



    /**
     * 保存 或者 更新  或者删除 一个实体类型   只有fun 执行成功返回true 才执行
     * @param fun
     * @param entity
     * @return
     * @param <T>
     */
    @Override
    public <T> Boolean saveOrUpdateOrDeleteObj(Supplier<Boolean> fun, T entity) {
        Boolean aBoolean = fun.get();
        if (aBoolean){
            return this.saveOrUpdateOrDeleteObj(entity);
        }
        return false;
    }

    /**
     * 批量保存
     * @param list
     * @return
     * @param <T>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public <T> Boolean batchSaveObj(List<T> list) {
        List<SysCommonLink> linkList = list.stream().map(this::getSysCommonLinkByMappingObj).collect(Collectors.toList());
        String type = this.getType();
        // 去重
        List<String> lIds = linkList.stream().map(SysCommonLink::getLeftId).distinct().collect(Collectors.toList());
        List<String> rIds = linkList.stream().map(SysCommonLink::getRightId).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, SysCommonLink> linkMap = linkList.stream()
                .collect(Collectors.toMap(item -> item.getLeftId()+item.getRightId(), link -> link, (existing, replacement) -> existing));

        switch (type) {
            case "1-1":
                throw new JeecgBootException("可以直接访问编辑接口");
            case "1-n":
                if (rIds !=null && rIds.size()==1){
                    throw new JeecgBootException("可以直接访问编辑接口");
                }
                return this.batchSaveHandle(rIds.get(0),lIds,false,linkMap);
            case "n-1":
                if (lIds !=null && lIds.size()==1){
                    throw new JeecgBootException("可以直接访问编辑接口");
                }
                return this.batchSaveHandle(lIds.get(0),rIds,true,linkMap);
            default:
                if (lIds != null && lIds.size()==1){
                    return this.batchSaveHandle(lIds.get(0),rIds,true,linkMap);
                }else if (rIds !=null && rIds.size()==1){
                    return this.batchSaveHandle(rIds.get(0),lIds,false,linkMap);
                }
                throw new JeecgBootException("数据格式错误");
        }
    }

    /**
     * 批量添加处理
     * @param id
     * @param ids
     * @param isLeft
     * @return
     */
    private Boolean batchSaveHandle(String id,List<String> ids,Boolean isLeft,Map<String, SysCommonLink> linkMap){
        if (isLeft){
            sysCommonLinkService.removeByLeftId(id,this.code);
        }else {
            sysCommonLinkService.removeByRightId(id,this.code);
        }
        List<SysCommonLink> linkList = new ArrayList<>();
        for (String idItem : ids) {
            if (isLeft){
                SysCommonLink item = linkMap.get(id + idItem);
                linkList.add(item);
            }else {
                SysCommonLink item = linkMap.get(idItem + id);
                linkList.add(item);
            }
        }
        return sysCommonLinkService.saveBatch(linkList);
    }

    /**
     * 删除关联表数据
     * @param fun
     * @return
     */
    @Override
    public Boolean delete(Consumer<R> fun) {
        R targetEntity = this.getQuery();
        fun.accept(targetEntity);
        // 开始删除数据
        // 根据映射的实体对象获取SysCommonLink
        SysCommonLink sysCommonLink = this.getSysCommonLinkByMappingObj(targetEntity);
        String leftValue =sysCommonLink.getLeftId();
        String rightValue =sysCommonLink.getRightId();
        // 连个都不为空就删除
        if (StringUtils.isNotBlank(leftValue) && StringUtils.isNotBlank(rightValue)){
            return  sysCommonLinkService.removeByLeftIdAndRightId(leftValue,rightValue,this.code);
        }else if (StringUtils.isNotBlank(rightValue)){
            return  sysCommonLinkService.removeByRightId(rightValue,this.code);
        }else if (StringUtils.isNotBlank(leftValue)){
            return  sysCommonLinkService.removeByLeftId(leftValue,this.code);
        }
        return false;
    }

    /**
     * 删除该关联表名 下的所有关联数据
     * @param tableName 用表名检查id 映射在左id 还是右id  然后根据id 删除
     * @param id 根据id 删除
     * @return
     */
    @Override
    public Boolean deleteByTableName(String tableName, String id) {
        if (!this.right.tableName.equals(tableName) && !this.left.tableName.equals(tableName)){
            log.info("未根据表名找到对应的");
            return false;
        }
        if (this.right.tableName.equals(tableName)){
            return  sysCommonLinkService.removeByRightId(id,this.code);
        }
        return  sysCommonLinkService.removeByLeftId(id,this.code);
    }

    /**
     * 根据表名 修复数据 删除关联表已经不存在的数据 或者 约束条件冲突的情况
     * @param tableName
     * @return
     */
    @Override
    public Boolean deleteByTableName(String tableName) {
        if (!this.right.tableName.equals(tableName) && !this.left.tableName.equals(tableName)){
            log.info("未根据表名找到对应的");
            return false;
        }
        if (this.right.tableName.equals(tableName)){
            return  sysCommonLinkService.repairDataByRightTableName(tableName,this.code);
        }
        return  sysCommonLinkService.repairDataByLeftTableName(tableName,this.code);
    }

    /**
     * 检查表名是否存在 与左右表
     * @param tableName
     * @return
     */
    @Override
    public Boolean checkTableNameExist(String tableName) {
        if (this.right.tableName.equals(tableName) || this.left.tableName.equals(tableName)){
            return true;
        }
        return false;
    }


}
