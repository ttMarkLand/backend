package com.example.demo.base.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    private String issuer;
    private String audience;
    private int accessTokenTtlSeconds;
    private String secretCurrentBase64;
    private String secretPreviousBase64;

}