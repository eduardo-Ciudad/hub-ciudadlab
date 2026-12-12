package br.com.ciudadlab.hub.modules.auth.application.port.out;

import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {

    Optional<RefreshToken> buscarPorHash(String tokenHash);

    RefreshToken salvar(RefreshToken refreshToken);

    void revogarTodosDoUsuario(UUID usuarioId);
}
