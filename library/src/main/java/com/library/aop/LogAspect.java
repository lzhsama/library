package com.library.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;

/**
 * 日志切面类
 * 使用AOP技术实现方法调用日志记录
 * 记录方法开始、结束及异常信息
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    // 拦截所有 service 和 controller 包下的方法调用（可根据实际修改）
    @Pointcut("execution(* com.library.controller..*(..)) || execution(* com.library.service..*(..))")
    public void logPointcut() {}

    /**
     * 环绕通知，用于记录方法的执行日志
     * @param joinPoint 连接点，可以获取方法执行的信息
     * @return 方法执行的结果
     * @throws Throwable 方法执行过程中可能抛出的异常
     */
    @Around("logPointcut()")
    public Object logMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录方法开始执行的时间戳
        long start = System.currentTimeMillis();

        // 获取方法签名，从中提取类名、方法名和方法参数
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();
        Object[] args = joinPoint.getArgs();

        // 记录方法开始执行的日志信息
        log.info(">>> [START] {}.{}({})", className, methodName, Arrays.toString(args));

        Object result = null;
        try {
            // 执行目标方法，并获取返回结果
            result = joinPoint.proceed(); // 执行方法
            // 计算方法执行耗时，并记录方法正常结束的日志
            long duration = System.currentTimeMillis() - start;
            log.info("<<< [END] {}.{} => Result: {} ({} ms)", className, methodName, result, duration);
            return result;
        } catch (Throwable throwable) {
            // 捕获并记录方法执行过程中的异常信息
            log.error("!!! [ERROR] {}.{}() threw exception: {}", className, methodName, throwable.getMessage(), throwable);
            throw throwable;
        }
    }
}
