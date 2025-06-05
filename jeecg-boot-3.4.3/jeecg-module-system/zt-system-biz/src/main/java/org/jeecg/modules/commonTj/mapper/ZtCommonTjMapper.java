package org.jeecg.modules.commonTj.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 公共的统计Mapper
 * 不允许 直接注入该Mapper 查询，使用该里面的所有方法都必须对参数 进行sql注入检查
 * @author 13603
 */
@Component
public interface ZtCommonTjMapper {


    /**
     * 更具表名和筛选条件 统计求和
     * 使用该方法都必须对参数进行【sql注入检查】
     * @param table  表名
     * @param jhName  聚合
     * @param queryWrapper 筛选条件
     * @return
     */
    Double getSum(@Param("table") String table, @Param("jhName")String jhName, @Param(Constants.WRAPPER) Wrapper<?> queryWrapper);

    /**
     * 更具表名 查询条件 和多聚合条件 查询数据
     * @param table
     * @param jhNameList
     * @param queryWrapper
     * @return
     */
    Map<String, Object> getSumMap(@Param("table") String table, @Param("jhNameList") List<String> jhNameList, @Param(Constants.WRAPPER) Wrapper<?> queryWrapper);


    /**
     * 根据表名 查询条件 多分组列表 和多分组条件 查询数据
     * @param table
     * @param groupNameList
     * @param groupByNameList
     * @param jhNameList
     * @param queryWrapper
     * @return
     */
    List<Map<String, Object>> getGroup(@Param("table")String table,@Param("groupNameList") List<String> groupNameList,@Param("groupByNameList") List<String> groupByNameList,@Param("jhNameList") List<String> jhNameList, @Param(Constants.WRAPPER) Wrapper<?> queryWrapper);
   }
