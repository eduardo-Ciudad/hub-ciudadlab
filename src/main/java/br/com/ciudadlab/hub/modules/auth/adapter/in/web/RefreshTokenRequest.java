package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token é obrigatório") String refreshToken) {
}
