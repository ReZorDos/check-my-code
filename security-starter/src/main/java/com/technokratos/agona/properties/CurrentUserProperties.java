package com.technokratos.agona.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Setter
@Getter
@ConfigurationProperties(prefix = "app.security.current-user")
public class CurrentUserProperties {

    private String idClaim = "sub";
    private String usernameClaim = "preferred_username";
    private String emailClaim = "email";

}
