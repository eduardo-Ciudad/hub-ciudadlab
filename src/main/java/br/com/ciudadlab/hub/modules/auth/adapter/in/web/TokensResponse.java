package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;

public record TokensResponse(String accessToken, String refreshToken, String tokenType) {

    static TokensResponse de(TokensEmitidos tokens) {
        return new TokensResponse(tokens.accessToken(), tokens.refreshToken(), "Bearer");
    }
}
