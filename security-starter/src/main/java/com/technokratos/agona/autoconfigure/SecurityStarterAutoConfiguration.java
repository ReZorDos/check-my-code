package com.technokratos.agona.autoconfigure;

import com.technokratos.agona.config.OpenApiSecurityConfig;
import com.technokratos.agona.currentuser.CurrentUserFacade;
import com.technokratos.agona.currentuser.CurrentUserHolder;
import com.technokratos.agona.currentuser.SecurityContextCurrentUserFacade;
import com.technokratos.agona.properties.CurrentUserProperties;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@EnableConfigurationProperties(CurrentUserProperties.class)
@Import(OpenApiSecurityConfig.class)
public class SecurityStarterAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(CurrentUserFacade.class)
    public CurrentUserFacade currentUserFacade(CurrentUserProperties properties) {
        return new SecurityContextCurrentUserFacade(
                properties.getIdClaim(),
                properties.getUsernameClaim(),
                properties.getEmailClaim()
        );
    }

    @Bean
    public SmartInitializingSingleton currentUserFacadeInitializer(CurrentUserFacade currentUserFacade) {
        return () -> CurrentUserHolder.setFacade(currentUserFacade);
    }
}
