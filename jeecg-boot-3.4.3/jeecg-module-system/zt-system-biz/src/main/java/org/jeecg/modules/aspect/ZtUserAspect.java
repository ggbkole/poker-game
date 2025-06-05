package org.jeecg.modules.aspect;

import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.enums.UserMarkEnum;
import org.jeecg.modules.aspect.annotation.ZtOutSideUser;
import org.springframework.stereotype.Component;

import javax.naming.NoPermissionException;
import java.util.regex.Pattern;

/**
 * @author 13603
 */
@Aspect
@Component
@Slf4j
public class ZtUserAspect {


    /**
     * 定义切点Pointcut
     */
    @Pointcut("(@within(org.springframework.web.bind.annotation.RestController)) && execution(* *(..))")
    public void pointCut() {
    }

    /**
     * 前置切入方法，校验用户类型
     * @param joinPoint 连接点
     */
    @Before("pointCut()")
    public void before(JoinPoint joinPoint) throws NoPermissionException {
        // 可以进入这里 证明是被Shiro 放行的 但是放行用户是不存在的
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser==null){
            return;
        }
        if (UserMarkEnum.INSIDE.getValue().equals(sysUser.getMark())){
            return;
        }
        // 假设这里有一个判断是否有外部访问注解的方法
        boolean hasExternalAccessAnnotation = hasExternalAccessAnnotation(joinPoint);
        if (!hasExternalAccessAnnotation) {
            throw new JeecgBootException("无权限访问");
        }

    }

    /**
     * 判断方法是否有外部访问注解
     * @param joinPoint 连接点
     * @return 是否有外部访问注解
     */
    private boolean hasExternalAccessAnnotation(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 这里假设 @zt 注解的全限定名是 org.jeecg.annotations.Zt
        return signature.getMethod().isAnnotationPresent(ZtOutSideUser.class);
    }



}
