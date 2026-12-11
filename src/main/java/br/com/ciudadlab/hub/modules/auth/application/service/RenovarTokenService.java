package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.RefreshTokenInvalidoException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RenovarTokenUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Transactional
public class RenovarTokenService implements RenovarTokenUseCase {

    private final TokenProviderPort tokenProvider;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final EmissorDeTokens emissorDeTokens;
    private final Clock clock;

    public RenovarTokenService(TokenProviderPort tokenProvider,
                               RefreshTokenRepositoryPort refreshTokenRepository,
                               EmissorDeTokens emissorDeTokens,
                               Clock clock) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emissorDeTokens = emissorDeTokens;
        this.clock = clock;
    }

    @Override
    public TokensEmitidos executar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new RefreshTokenInvalidoException();
        }

        RefreshToken atual = refreshTokenRepository.buscarPorHash(tokenProvider.calcularHash(refreshToken))
                .orElseThrow(RefreshTokenInvalidoException::new);

        if (atual.isRevogado()) {
            refreshTokenRepository.revogarTodosDoUsuario(atual.getUsuarioId());
            throw new RefreshTokenInvalidoException();
        }

        if (!atual.estaValido(clock.instant())) {
            throw new RefreshTokenInvalidoException();
        }

        atual.revogar();
        refreshTokenRepository.salvar(atual);

        return emissorDeTokens.emitirPara(atual.getUsuarioId());
    }
}
