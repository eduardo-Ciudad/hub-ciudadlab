package br.com.ciudadlab.hub.modules.auth.application.port.out;

import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepositoryPort {

    boolean existePorEmail(Email email);

    Optional<Usuario> buscarPorEmail(Email email);

    Usuario salvar(Usuario usuario);
}
