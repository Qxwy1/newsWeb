package org.example.newsweb.Aspect;


import jakarta.annotation.Resource;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.newsweb.entity.SystemLog;
import org.example.newsweb.service.ServeImpl.SystemLogServiceImpl;
import org.example.newsweb.util.ThreadLocalUtil;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 日志切面
 */
@Component
@Aspect
class LogAspect {

    @Resource
    private SystemLogServiceImpl systemLogService;

    @Pointcut("execution(* org.example.newsweb.control..*(..))")
    public void controlMethods(){}

    @Around("controlMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        //获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();

        // 排除登录和注册方法和获取验证码 - 直接执行并返回结果
        if ("login".equals(methodName) || "registry".equals(methodName) || "number".equals(methodName)) {
            return joinPoint.proceed(); // 直接返回执行结果
        }

        // 未登录用户不记录日志
        Map<String,Object> claims = ThreadLocalUtil.get();
        if (claims == null) {
            return joinPoint.proceed();
        }
        String email = (String) claims.get("email");

        SystemLog systemLog = new SystemLog();
        systemLog.setEmail(email);
        systemLog.setMethod(methodName);
        systemLog.setCallTime(LocalDateTime.now());

        try {
            Object result = joinPoint.proceed();
            return result;
        } finally {
            systemLogService.InsertLog(systemLog);
        }
    }
}
