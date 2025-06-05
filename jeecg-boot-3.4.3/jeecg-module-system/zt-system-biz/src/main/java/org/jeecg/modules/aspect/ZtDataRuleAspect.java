package org.jeecg.modules.aspect;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.system.util.ZtDataRuleUtils;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.ztSystem.config.Bean.ZtDataRuleConfig;
import org.jeecg.modules.ztSystem.entity.ZtDataRule;
import org.jeecg.modules.ztSystem.service.IZtDataRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 13603
 * 自定义数据规则的切面
 */
@Aspect
@Component
@Slf4j
@Order(Ordered.LOWEST_PRECEDENCE)
public class ZtDataRuleAspect {

    @Autowired
    private IZtDataRuleService ztDataRuleService;

    @Autowired
    private ZtDataRuleConfig dataRuleConfig;

    /**
     * 定义切点Pointcut
     */
    @Pointcut("execution(public * org.jeecg.modules..*.*Controller.*(..))")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object arround(ProceedingJoinPoint point) throws  Throwable{
        HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
        // 获取连接点的签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        // 获取方法名
        String methodName = signature.getMethod().getName();
        // 获取方法所在的类名
        String className = signature.getMethod().getDeclaringClass().getCanonicalName();
        String  fullMethodName = className + "." + methodName;
        List<ZtDataRuleConfig.DataRule> dataRuleList = dataRuleConfig.getDataRuleList();
        if (dataRuleList==null){
            return  point.proceed();
        }
        List<ZtDataRuleConfig.DataRule> collect = dataRuleList.stream().filter(item -> fullMethodName.equals(item.getClassMethod()) && item.isOpen() ).collect(Collectors.toList());
        if (collect.size() == 0){
            return  point.proceed();
        }
        log.info("开始拦截数据规则权限接口：{}" ,fullMethodName);
        // TODO 动态值匹配 系统变量值 待完成
        ZtDataRule oneByCurrentUser = ztDataRuleService.getOneByCurrentUser(fullMethodName);
        if (oneByCurrentUser != null){
            log.info("数据权限规则生效，拦截授权的查询规则参数{}",oneByCurrentUser.toString());
            // 将JSON字符串转换为Map对象
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> map = gson.fromJson(oneByCurrentUser.getRuleValue(), type);

            // 创建一个新的请求参数Map
            Map<String, String[]> parameterMap = request.getParameterMap();
            Map<String, String[]> newParameterMap = new HashMap<>(parameterMap);

            // 输出Map中的键值对
            map.forEach((key, value) -> {
                if (value instanceof String){
                    String[] jsonStrArr = {(String) value};
                    newParameterMap.put(key,jsonStrArr);
                }else {
                    String[] jsonStrArr = {gson.toJson(value)};
                    newParameterMap.put(key,jsonStrArr);
                }

            });
            // 设置新的请求参数Map
            ZtDataRuleUtils.setDataRuleConfig(newParameterMap);
        }

        return  point.proceed();
    }

}
