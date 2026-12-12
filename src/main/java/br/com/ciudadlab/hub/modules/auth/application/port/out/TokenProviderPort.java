package br.com.ciudadlab.hub.modules.auth.application.port.out;

import java.util.UUID;

public interface TokenProviderPort {

    String gerarAccessToken(UUID usuarioId);

    String gerarRefreshToken();

    String calcularHash(String refreshToken);
}
