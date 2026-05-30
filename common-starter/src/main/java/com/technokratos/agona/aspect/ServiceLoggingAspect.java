package com.technokratos.agona.aspect;

import com.technokratos.agona.properties.LoggingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Slf4j
@Aspect
@RequiredArgsConstructor
public class ServiceLoggingAspect {

    private final LoggingProperties properties;

    @Pointcut("@within(org.springframework.stereotype.Service) && execution(public * *(..))")
    public void serviceMethods() {}

    @Pointcut("@within(org.springframework.stereotype.Repository) && execution(public * *(..))")
    public void repositoryMethods() {}

    @Around("serviceMethods()")
    public Object logService(ProceedingJoinPoint pjp) throws Throwable {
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

    @Around("repositoryMethods()")
    public Object logRepository(ProceedingJoinPoint pjp) throws Throwable {
        if (!properties.isRepositoryEnabled()) {
            return pjp.proceed();
        }
        String label = label(pjp);
        log.debug("START  [{}]", label);
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            log.debug("DONE  [{}] | {}ms", label, ms(start));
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
