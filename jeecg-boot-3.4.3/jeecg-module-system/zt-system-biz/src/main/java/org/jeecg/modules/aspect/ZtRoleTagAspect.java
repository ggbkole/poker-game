package org.jeecg.modules.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.aspect.annotation.ZtDelectRoleTag;
import org.jeecg.modules.ztSystem.service.ISysRoleTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * TODO 待改善 比如删除失败后 就不用继续删除了 事务回滚等
 * @author 13603
 */
@Aspect
@Component
@Slf4j
public class ZtRoleTagAspect {

    @Autowired
    private ISysRoleTagService sysRoleTagService;

    /**
     * 定义切点Pointcut
     */
    @Pointcut("@annotation(org.jeecg.modules.aspect.annotation.ZtDelectRoleTag)")
    public void excudeService() {
    }


    @Around("excudeService()")
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        Object obj = pjp.proceed();
        Result result;
        if (obj instanceof Result) {
            result   =(Result)obj;
        }else {
            return obj;
        }
        // 获取参数
        Object[] args = pjp.getArgs();
        if (result==null ||  args==null || args.length<=0){
            return obj;
        }


        // 获取ids
        String ids = (String)args[0];
        List<String> idList = Arrays.asList(ids.split(","));

        // 获取切点方法上的注解
        MethodSignature methodSignature = (MethodSignature) pjp.getSignature();
        Method method = methodSignature.getMethod();
        ZtDelectRoleTag annotation = method.getAnnotation(ZtDelectRoleTag.class);

        String code = annotation.code();
        String table = annotation.table();

        this.handle(idList,code,table);
        log.debug("ZtRoleTagAspect.....");
        return obj;
    }

    private void handle(List<String> idList,String code,String table) {
        log.info("ZtRoleTagAspect.....,code:"+code+"table:"+table);
        // TODO 删除授权相关的数据
        sysRoleTagService.removeByTagIds(idList);
    }


}
