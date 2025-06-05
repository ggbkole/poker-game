package org.jeecg.modules.aspect;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.aspect.annotation.ZtUpdateLog;
import org.jeecg.modules.system.service.ISysDataLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 *  数据更新的全局日志记录  切点
 * @author 13603
 */
@Aspect
@Component
@Slf4j
public class ZtUpdateLogAspect {
    /**
     * 数据 日志记录
     */
    @Autowired
    private ISysDataLogService sysDataLogService;

    private Gson gson = new Gson();


    /**
     * 需要记录日志的方法
     */
    private static final Map<String,String> METHODS_Map;
    static {
        METHODS_Map = new HashMap<>();
        METHODS_Map.put("add","json");
        METHODS_Map.put("edit","json");
        METHODS_Map.put("delete","comment");
        METHODS_Map.put("deleteBatch","comment");
    }

    /**
     * 定义标记了 ZtUpdateLog 注解的Controller 需要拦截的方法
     */
    @Pointcut("@within(org.jeecg.modules.aspect.annotation.ZtUpdateLog)")
    public void pointCut() {
    }

    /**
     * 环绕通知记录日志
     * @param point
     * @return
     * @throws Throwable
     */
    @Around("pointCut()")
    public Object arround(ProceedingJoinPoint point) throws  Throwable{
        HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
        // 获取连接点的签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        // 获取目标类的class
        Class<?> targetClass = signature.getDeclaringType();
        ZtUpdateLog annotation = targetClass.getAnnotation(ZtUpdateLog.class);
        String tableName = annotation.tableName();
        // 获取方法名
        String methodName = signature.getMethod().getName();
        // 如果方法名不是添加、修改、删除、批量删除，则无需记录日志
        String type = METHODS_Map.get(methodName);
        if (type==null){
            return  point.proceed();
        }
        // 目标方法执行后返回值
        Object proceed = point.proceed();

        // 获取方法的参数
        Object[] args = point.getArgs();
        Object obj = args[0];
        if (obj ==null){
            return  proceed;
        }
        // 如果直接是字符串类型 且是删除 或者是批量删除 则记录删除的id 即可
        if (obj instanceof String && ( "delete".equals(methodName) || "deleteBatch".equals(methodName) ) ){
            String  ids = (String)obj;
            sysDataLogService.addDataLog(tableName,null,ids,type);
        }else {
            // 填加和更新
            String json = gson.toJson(obj);
            Field idField = obj.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            String id = (String)idField.get(obj);
            sysDataLogService.addDataLog(tableName,id,json,type);
        }

        return  proceed;
    }

}
