package br.com.ciudadlab.hub.modules.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AuthProperties(Jwt jwt, Registro registro) {

    public record Jwt(String secret, Duration accessTokenExpiracao, Duration refreshTokenExpiracao) {
    }

    public record Registro(boolean habilitado) {
    }
}
