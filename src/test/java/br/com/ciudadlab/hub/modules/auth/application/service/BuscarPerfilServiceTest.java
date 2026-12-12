package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.UsuarioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.PerfilUsuario;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarPerfilServiceTest {

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Test
    void deveRetornarOPerfilSemOHashDaSenha() {
        Usuario usuario = Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", Instant.parse("2026-12-11T10:00:00Z"));
        when(usuarioRepository.buscarPorId(usuario.getId())).thenReturn(Optional.of(usuario));

        PerfilUsuario perfil = new BuscarPerfilService(usuarioRepository).executar(usuario.getId());

        assertThat(perfil.id()).isEqualTo(usuario.getId());
        assertThat(perfil.nome()).isEqualTo("Eduardo");
        assertThat(perfil.email()).isEqualTo("eduardo@email.com");
    }

    @Test
    void usuarioInexistenteDeveLancarExcecao() {
        UUID id = UUID.randomUUID();
        when(usuarioRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new BuscarPerfilService(usuarioRepository).executar(id))
                .isInstanceOf(UsuarioNaoEncontradoException.class);
    }
}
