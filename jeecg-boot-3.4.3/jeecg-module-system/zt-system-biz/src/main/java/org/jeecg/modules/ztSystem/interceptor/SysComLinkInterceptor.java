package org.jeecg.modules.ztSystem.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TODO xue
 * 通用关联表 级联删除数据 sql拦截器
 * @author 13603
 */
@Slf4j
@Component
@Intercepts({ @Signature(type = Executor.class, method = "update", args = { MappedStatement.class, Object.class }) })
public class SysComLinkInterceptor implements Interceptor {

    @Autowired
    @Lazy
    private ISysCommonLinkService sysCommonLinkService;


    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object result = invocation.proceed();
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        String sql = mappedStatement.getBoundSql(parameter).getSql();
        String tableName = extractTableNameFromSql(sql);
        if (!this.check(mappedStatement.getSqlCommandType(),tableName,mappedStatement.getId(),result)) {
            return result;
        }
        log.info("{}表在通用关联表中有注册，删除对应表时也会级联删除关联表数据，原表的删除语句{},对应Mapper:{}",tableName,sql,mappedStatement.getId());
        // 如果参数为空 但是是删除语句 还是相关的表
        if (parameter == null) {
            sysCommonLinkService.removeAllHandelByTableName(tableName);
            log.info("未知删除操作时：请检查删除:"+tableName+"表的操作 sql:"+sql);
        }
        String id = "";
        if (parameter instanceof String){
            id = (String) parameter;
            sysCommonLinkService.removeAllHandelByTableNameAndId(tableName,id);
            return result;
        }
        if (parameter instanceof Map<?, ?>){
            Map<?, ?> map = (Map<?, ?>) parameter;
            parameter = map.get("param1");
            if (parameter == null) {
                log.info("未知删除操作时：请检查删除:"+tableName+"表的操作 sql:"+sql);
                sysCommonLinkService.removeAllHandelByTableName(tableName);
            }
            if (parameter instanceof List<?>){
                List<?> list = (List<?>) parameter;
                for (Object item : list) {
                    id = (String) item;
                    sysCommonLinkService.removeAllHandelByTableNameAndId(tableName,id);
                }
                return result;
            }
        }
        try {
            Field[] allFields = oConvertUtils.getAllFields(parameter);
            for (Field field : allFields) {
                if (!"id".equals(field.getName())){
                    continue;
                }
                field.setAccessible(true);
                id = (String)field.get(parameter);
                if (StringUtils.isNotBlank(id)){
                    sysCommonLinkService.removeAllHandelByTableNameAndId(tableName,id);
                    return result;
                }
            }
        }catch (Exception e){

        }
        sysCommonLinkService.removeAllHandelByTableName(tableName);
        return result;
    }

    @Override
    public Object plugin(Object target) {
        return Interceptor.super.plugin(target);
    }

    @Override
    public void setProperties(Properties properties) {
        Interceptor.super.setProperties(properties);
    }


    /**
     * 根据sql 获取表名
     * @param sql
     * @return
     */
    private String extractTableNameFromSql(String sql) {
        String regex = "FROM\\s+([\\w.]+)";
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(sql);
        if (matcher.find()) {
            return matcher.group(1);
        } else {
            // 如果没有匹配到表名，可以根据实际情况返回默认值或者抛出异常
           return "";
        }
    }

    /**
     * 校验是否 符合自动删除的标准
     * @param sqlCommandType
     * @param tableName
     * @return
     */
    private Boolean check(SqlCommandType sqlCommandType,String tableName,String sqlId,Object result){
        if (result==null){
            return false;
        }
        if (result instanceof Integer){
            Integer num = (Integer)result;
            if (num<=0){
                return false;
            }
        }else {
            return false;
        }
        Map<String, ICommonLinkHandelService<?,?,?>> serviceMap = sysCommonLinkService.getAllCommonLinkHandel();
        if (SqlCommandType.DELETE == sqlCommandType){
            for (String key : serviceMap.keySet()) {
                ICommonLinkHandelService<?,?,?> linkHandelService = serviceMap.get(key);
                Boolean aBoolean = linkHandelService.checkTableNameExist(tableName);
                if (aBoolean){
                    return true;
                }
            }
        }
        return false;
    }
}
