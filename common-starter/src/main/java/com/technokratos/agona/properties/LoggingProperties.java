package com.technokratos.agona.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "logging.aop")
public class LoggingProperties {

    private boolean enabled = true;
    private boolean controllerEnabled = true;
    private boolean serviceEnabled = true;
    private boolean kafkaEnabled = true;
    private boolean repositoryEnabled = false;

}
