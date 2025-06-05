package org.jeecg.common.system.query;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @author 13603
 */
@Slf4j
public class ZtQueryGenerator extends QueryGenerator {
    /**
     * 高级查询数量
     */
    public static final String SUPER_QUERY_LIST = "superQueryList";

    public static final String SUPER_QUERY_LIST_TYPE = "superQueryListType";

    private static final String SUPER_QUERY_PARAMS = "superQueryParams";


    /**
     * 高级查询
     * @param queryWrapper 查询对象
     * @param parameterMap 参数对象
     * @param fieldColumnMap 实体字段和数据库列对应的map
     */
    public static void ztDoSuperQuery(QueryWrapper<?> queryWrapper, Map<String, String[]> parameterMap, Map<String,String> fieldColumnMap) {
        if(parameterMap!=null&& parameterMap.containsKey(SUPER_QUERY_LIST)){
            String superQueryList = parameterMap.get(SUPER_QUERY_LIST)[0];
            String superQueryMatchType = parameterMap.get(SUPER_QUERY_LIST_TYPE) != null ? parameterMap.get(SUPER_QUERY_LIST_TYPE)[0] : MatchTypeEnum.AND.getValue();
            MatchTypeEnum matchType = MatchTypeEnum.getByValue(superQueryMatchType);
            // update-begin--Author:sunjianlei  Date:20200325 for：高级查询的条件要用括号括起来，防止和用户的其他条件冲突 -------
            try {
                superQueryList = URLDecoder.decode(superQueryList, "UTF-8");
                List<ZtQueryList> queryList = JSON.parseArray(superQueryList, ZtQueryList.class);
                queryWrapper.and(andWrapper -> {
                    for (ZtQueryList item : queryList) {
                        String superQueryParams = item.getSuperQueryParams();
                        MatchTypeEnum byValue = MatchTypeEnum.getByValue(item.getSuperQueryMatchType());
                        List<QueryCondition> conditions = JSON.parseArray(superQueryParams, QueryCondition.class);
                        if (conditions == null || conditions.size() == 0) {
                            return;
                        }
                        //如果是AND
                        if (MatchTypeEnum.AND.equals(matchType)){
                            andWrapper.and(wrapper->{
                                wrapperConditions(wrapper,conditions,fieldColumnMap,byValue);
                            });
                        }else {
                            andWrapper.or(wrapper->{
                                wrapperConditions(wrapper,conditions,fieldColumnMap,byValue);
                            });
                        }

                    }
                });

            } catch (UnsupportedEncodingException e) {
                log.error("--高级查询参数转码失败：", e);
            } catch (Exception e) {
                log.error("--高级查询拼接失败：" + e.getMessage());
                e.printStackTrace();
            }
            // update-end--Author:sunjianlei  Date:20200325 for：高级查询的条件要用括号括起来，防止和用户的其他条件冲突 -------
        }
        //processlog.info(" superQuery getCustomSqlSegment: "+ queryWrapper.getCustomSqlSegment());

    }


    /**
     *
     * 获取查询条件构造器QueryWrapper实例 通用查询条件已被封装完成
     * @param beanMap 不确定的实体类对应的map
     * @param clazz 对应的实体类的class
     * @param parameterMap request.getParameterMap()
     * @return QueryWrapper实例
     */
    public static QueryWrapper<?> initQueryWrapper(Map<String,Object> beanMap,Class<?> clazz,Map<String, String[]> parameterMap){
        Object bean = null;
        try {
            bean = clazz.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        bean = BeanUtil.fillBeanWithMapIgnoreCase(beanMap, bean, false);
        QueryWrapper<?> queryWrapper = new QueryWrapper<>();
        ZtQueryGenerator.checkQuery(clazz, parameterMap);
        installMplus(queryWrapper, bean, parameterMap);
        return queryWrapper;
    }

    public static<T> QueryWrapper<T> initQueryWrapper(Class<T> clazz,String filterSql){
        // TODO beanMap  也从 filterSql 获取 后续实现 主要是为了和我们列表的查询达成统一
        Map<String,Object> beanMap = parseQueryString2(filterSql);
        // parameterMap 需要从 filterSql 解析获取
        Map<String, String[]> parameterMap = parseQueryString(filterSql);
        QueryWrapper<?> queryWrapper = ZtQueryGenerator.initQueryWrapper(beanMap, clazz, parameterMap);
        return (QueryWrapper<T>)queryWrapper;
    }


    /**
     * 解析url传递参数的格式转化为map
     * @param queryString
     * @return
     */
    public static Map<String, String[]> parseQueryString(String queryString){
        Map<String, List<String>> tempParams = null;
        try {
            tempParams = parseQueryString1(queryString);
        } catch (URISyntaxException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        Map<String, String[]> queryParams = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : tempParams.entrySet()) {
            queryParams.put(entry.getKey(), entry.getValue().toArray(new String[0]));
        }
        return queryParams;
    }

    public static Map<String, Object> parseQueryString2(String queryString){
        Map<String, List<String>> tempParams = null;
        try {
            tempParams = parseQueryString1(queryString);
        } catch (URISyntaxException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        Map<String, Object> queryParams = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : tempParams.entrySet()) {
            queryParams.put(entry.getKey(), entry.getValue().get(0));
        }
        return queryParams;
    }
    /**
     * 解析url传递参数的格式转化为map
     * @param queryString
     * @return
     */
    public static Map<String, List<String>> parseQueryString1(String queryString) throws URISyntaxException, UnsupportedEncodingException {
        Map<String, List<String>> queryParams = new HashMap<>();
        if (queryString != null && !queryString.isEmpty()) {
            String[] pairs = queryString.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                String key = URLDecoder.decode(idx > 0 ? pair.substring(0, idx) : pair, StandardCharsets.UTF_8.toString());
                String value = idx > 0 && pair.length() > idx + 1 ? URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.toString()) : null;

                queryParams.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        }
        return queryParams;
    }



    public static Boolean checkQuery(Class<?> clazz,Map<String, String[]> parameterMap){
        Field[] allFields = getAllFields(clazz);
        Map<String,Field> fieldMap = new HashMap<>();
        for (Field field : allFields) {
            TableField annotation = field.getAnnotation(TableField.class);
            if (annotation!=null && !annotation.exist()){
                continue;
            }
            fieldMap.put(field.getName(),field);
        }
        // 检查字段是否存在
        String[] superQueryList = parameterMap.get(ZtQueryGenerator.SUPER_QUERY_LIST);
        List<String> checkList = new ArrayList<>();
        try {
            if (superQueryList == null) {
                //简单高级查询检查
                if (!parameterMap.containsKey(SUPER_QUERY_PARAMS)){
                    return false;
                }
                String superQueryParams = parameterMap.get(SUPER_QUERY_PARAMS)[0];
                superQueryParams = URLDecoder.decode(superQueryParams, "UTF-8");
                checkList.add(superQueryParams);
            }else {
                String superQueryStr = null;
                superQueryStr = URLDecoder.decode(superQueryList[0], "UTF-8");
                List<ZtQueryList> queryList = JSON.parseArray(superQueryStr, ZtQueryList.class);
                for (ZtQueryList item : queryList) {
                    checkList.add(item.getSuperQueryParams());
                }
            }
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }

        // 检查 checkList
        for (String checkItem : checkList) {
            List<QueryCondition> conditions = JSON.parseArray(checkItem, QueryCondition.class);
            for (QueryCondition condition : conditions) {
                String fieldName = condition.getField();
                Field field = fieldMap.get(fieldName);
                if (field == null){
                    throw new JeecgBootException("【" + fieldName + "】字段不存在");
                }
            }
        }
        return true;
    }


    /**
     * 获取实体类字段
     * @param clazz
     * @return
     */
    public static Field[] getAllFields(Class<?> clazz){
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
     *  构建查询条件
     * @param wrapper
     * @param conditions
     * @param fieldColumnMap
     * @param byValue
     */
    private static void wrapperConditions(QueryWrapper<?> wrapper, List<QueryCondition> conditions,Map<String,String> fieldColumnMap,MatchTypeEnum byValue){
        for (int i = 0; i < conditions.size(); i++) {
            QueryCondition rule = conditions.get(i);
            if (oConvertUtils.isNotEmpty(rule.getField()) && oConvertUtils.isNotEmpty(rule.getRule()) && oConvertUtils.isNotEmpty(rule.getVal())) {
                log.debug("SuperQuery ==> " + rule.toString());
                //update-begin-author:taoyan date:20201228 for: 【高级查询】 oracle 日期等于查询报错
                Object queryValue = rule.getVal();
                if("date".equals(rule.getType())){
                    queryValue = DateUtils.str2Date(rule.getVal(),DateUtils.date_sdf.get());
                }else if("datetime".equals(rule.getType())){
                    queryValue = DateUtils.str2Date(rule.getVal(), DateUtils.datetimeFormat.get());
                }
                QueryGenerator.addEasyQuery(wrapper, fieldColumnMap.get(rule.getField()), QueryRuleEnum.getByValue(rule.getRule()), queryValue);

                // 如果拼接方式是OR，就拼接OR
                if (MatchTypeEnum.OR == byValue && i < (conditions.size() - 1)) {
                    wrapper.or();
                }
            }
        }
    }
}
