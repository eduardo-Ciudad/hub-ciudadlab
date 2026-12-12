package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.port.in.LogoutUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class LogoutService implements LogoutUseCase {

    private final TokenProviderPort tokenProvider;
    private final RefreshTokenRepositoryPort refreshTokenRepository;

    public LogoutService(TokenProviderPort tokenProvider, RefreshTokenRepositoryPort refreshTokenRepository) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public void executar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        refreshTokenRepository.buscarPorHash(tokenProvider.calcularHash(refreshToken))
                .filter(token -> !token.isRevogado())
                .ifPresent(token -> {
                    token.revogar();
                    refreshTokenRepository.salvar(token);
                });
    }
}
