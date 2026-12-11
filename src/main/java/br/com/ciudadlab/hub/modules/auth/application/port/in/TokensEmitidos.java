package br.com.ciudadlab.hub.modules.auth.application.port.in;

public record TokensEmitidos(String accessToken, String refreshToken) {
}
