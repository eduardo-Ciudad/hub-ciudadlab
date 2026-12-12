package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository repository;

    public RefreshTokenPersistenceAdapter(RefreshTokenJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<RefreshToken> buscarPorHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash);
    }

    @Override
    public RefreshToken salvar(RefreshToken refreshToken) {
        return repository.save(refreshToken);
    }

    @Override
    @Transactional
    public void revogarTodosDoUsuario(UUID usuarioId) {
        repository.revogarTodosAtivosDoUsuario(usuarioId);
    }
}
