package com.technokratos.agona.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Slf4j
@Aspect
public class ControllerLoggingAspect {

    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)")
    public void restControllerMethods() {}

    @Pointcut(
            "@within(org.springframework.web.bind.annotation.ControllerAdvice) || " +
            "@within(org.springframework.web.bind.annotation.RestControllerAdvice)"
    )
    public void controllerAdviceMethods() {}

    @Around("restControllerMethods() || controllerAdviceMethods()")
    public Object log(ProceedingJoinPoint pjp) throws Throwable {
        String label = label(pjp);
        log.info("START  [{}]", label);
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            log.info("DONE  [{}] | {}ms", label, ms(start));
            return result;
        } catch (Exception ex) {
            log.warn("ERROR  [{}] threw {}='{}' | {}ms",
                    label, ex.getClass().getSimpleName(), ex.getMessage(), ms(start));
            throw ex;
        }
    }

    private String label(ProceedingJoinPoint pjp) {
        return pjp.getTarget().getClass().getSimpleName() + "." + pjp.getSignature().getName();
    }

    private long ms(long start) {
        return System.currentTimeMillis() - start;
    }
}
