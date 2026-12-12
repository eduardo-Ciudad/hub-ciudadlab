package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;

    public UsuarioPersistenceAdapter(UsuarioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorEmail(Email email) {
        return repository.existsByEmail(email);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(Email email) {
        return repository.findByEmail(email);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        return repository.save(usuario);
    }
}
