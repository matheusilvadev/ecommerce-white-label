package com.ecommerce.auth.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    @NotBlank
    private String privateKey;

    @NotBlank
    private String publicKey;

    @Positive
    private long accessTokenExpiration = 900;     // 15 minutos

    @Positive
    private long refreshTokenExpiration = 604800; // 7 dias
}
