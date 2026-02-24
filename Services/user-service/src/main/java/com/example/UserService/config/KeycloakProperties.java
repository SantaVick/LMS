package com.example.UserService.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    private String authServerUrl;
    private String realm;
    private String clientId;
    private String clientSecret;
    private String adminUsername;
    private String adminPassword;
    private String adminClientId;

    // SSL configuration
    private String sslRequired = "external";
    private boolean useResourceRoleMappings = true;
    private boolean bearerOnly = true;
    private boolean publicClient = false;

    // Token configuration
    private int connectionPoolSize = 20;
    private int socketTimeout = 5000;
    private int connectionTimeout = 5000;
    private int connectionTTL = 5000;
}
