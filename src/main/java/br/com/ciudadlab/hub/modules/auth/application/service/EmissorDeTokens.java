package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

public class EmissorDeTokens {

    private final TokenProviderPort tokenProvider;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final Clock clock;
    private final Duration validadeRefreshToken;

    public EmissorDeTokens(TokenProviderPort tokenProvider,
                           RefreshTokenRepositoryPort refreshTokenRepository,
                           Clock clock,
                           Duration validadeRefreshToken) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.clock = clock;
        this.validadeRefreshToken = validadeRefreshToken;
    }

    public TokensEmitidos emitirPara(UUID usuarioId) {
        String accessToken = tokenProvider.gerarAccessToken(usuarioId);
        String refreshToken = tokenProvider.gerarRefreshToken();
        String hash = tokenProvider.calcularHash(refreshToken);

        refreshTokenRepository.salvar(RefreshToken.emitir(usuarioId, hash, clock.instant(), validadeRefreshToken));

        return new TokensEmitidos(accessToken, refreshToken);
    }
}
