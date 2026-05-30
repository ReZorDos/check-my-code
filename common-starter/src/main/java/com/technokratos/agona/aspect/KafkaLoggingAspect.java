package com.technokratos.agona.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Slf4j
@Aspect
public class KafkaLoggingAspect {

    @Pointcut("@annotation(org.springframework.kafka.annotation.KafkaListener)")
    public void kafkaListenerMethods() {}

    @Pointcut("within(*ProducerService) && execution(public * *(..))")
    public void kafkaProducerMethods() {}

    @Around("kafkaListenerMethods()")
    public Object logConsumer(ProceedingJoinPoint pjp) throws Throwable {
        String label = label(pjp);
        log.info("START  KAFKA receive [{}]", label);
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            log.info("DONE  KAFKA processed [{}] | {}ms", label, ms(start));
            return result;
        } catch (Exception ex) {
            log.warn("ERROR  KAFKA error [{}] threw {}='{}' | {}ms",
                    label, ex.getClass().getSimpleName(), ex.getMessage(), ms(start));
            throw ex;
        }
    }

    @Around("kafkaProducerMethods()")
    public Object logProducer(ProceedingJoinPoint pjp) throws Throwable {
        String label = label(pjp);
        log.info("START  KAFKA send [{}]", label);
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            log.info("DONE  KAFKA sent [{}] | {}ms", label, ms(start));
            return result;
        } catch (Exception ex) {
            log.warn("ERROR  KAFKA send failed [{}] threw {}='{}' | {}ms",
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
