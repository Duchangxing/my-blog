package com.myblog.aspect;

import com.myblog.util.LogUtils;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {

    private final LogUtils logUtils;

    @Around("@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public Object logControllerMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getMethod().getName();
        String className = signature.getDeclaringType().getSimpleName();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication != null ? authentication.getName() : "anonymous";

        long startTime = System.currentTimeMillis();
        Object result = null;
        try {
            result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            
            logUtils.logOperation(
                "CONTROLLER_CALL",
                username,
                String.format(
                    "Method: %s.%s, Duration: %dms, Status: SUCCESS",
                    className,
                    methodName,
                    (endTime - startTime)
                )
            );
            
            return result;
        } catch (Exception e) {
            logUtils.logOperation(
                "CONTROLLER_CALL",
                username,
                String.format(
                    "Method: %s.%s, Status: FAILED, Error: %s",
                    className,
                    methodName,
                    e.getMessage()
                )
            );
            throw e;
        }
    }

    @Around("execution(* com.myblog.service.*.*(..)) && !execution(* com.myblog.security.CustomUserDetailsService.*(..))")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getMethod().getName();
        String className = signature.getDeclaringType().getSimpleName();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication != null ? authentication.getName() : "anonymous";

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();

            logUtils.logOperation(
                "SERVICE_CALL",
                username,
                String.format(
                    "Method: %s.%s, Duration: %dms, Status: SUCCESS",
                    className,
                    methodName,
                    (endTime - startTime)
                )
            );

            return result;
        } catch (Exception e) {
            logUtils.logOperation(
                "SERVICE_CALL",
                username,
                String.format(
                    "Method: %s.%s, Status: FAILED, Error: %s",
                    className,
                    methodName,
                    e.getMessage()
                )
            );
            throw e;
        }
    }
}