package com.technokratos.agona.autoconfigure;

import com.technokratos.agona.aspect.ControllerLoggingAspect;
import com.technokratos.agona.aspect.KafkaLoggingAspect;
import com.technokratos.agona.aspect.ServiceLoggingAspect;
import com.technokratos.agona.filter.MdcLoggingFilter;
import com.technokratos.agona.properties.LoggingProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(prefix = "logging.aop", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(LoggingProperties.class)
public class LoggingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public FilterRegistrationBean<MdcLoggingFilter> mdcLoggingFilter(
            @Value("${spring.application.name:unknown-service}") String serviceName) {
        FilterRegistrationBean<MdcLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MdcLoggingFilter(serviceName));
        registration.setOrder(-90);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "logging.aop", name = "controller-enabled", havingValue = "true", matchIfMissing = true)
    public ControllerLoggingAspect controllerLoggingAspect() {
        return new ControllerLoggingAspect();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "logging.aop", name = "service-enabled", havingValue = "true", matchIfMissing = true)
    public ServiceLoggingAspect serviceLoggingAspect(LoggingProperties properties) {
        return new ServiceLoggingAspect(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "org.springframework.kafka.annotation.KafkaListener")
    @ConditionalOnProperty(prefix = "logging.aop", name = "kafka-enabled", havingValue = "true", matchIfMissing = true)
    public KafkaLoggingAspect kafkaLoggingAspect() {
        return new KafkaLoggingAspect();
    }
}
