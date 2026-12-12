package br.com.ciudadlab.hub.modules.auth.application.port.out;

import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepositoryPort {

    boolean existePorEmail(Email email);

    Optional<Usuario> buscarPorEmail(Email email);

    Optional<Usuario> buscarPorId(UUID id);

    Usuario salvar(Usuario usuario);
}
