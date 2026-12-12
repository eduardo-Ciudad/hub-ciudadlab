package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.UsuarioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.auth.application.port.in.PerfilUsuario;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class BuscarPerfilService implements BuscarPerfilUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    public BuscarPerfilService(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public PerfilUsuario executar(UUID usuarioId) {
        Usuario usuario = usuarioRepository.buscarPorId(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
        return new PerfilUsuario(usuario.getId(), usuario.getNome(), usuario.getEmail().valor());
    }
}
