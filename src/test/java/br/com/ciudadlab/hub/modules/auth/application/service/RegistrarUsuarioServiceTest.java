package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.EmailJaCadastradoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RegistroDesabilitadoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.SenhaFracaException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.RegistrarUsuarioComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.UsuarioRegistrado;
import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.exception.EmailInvalidoException;
import br.com.ciudadlab.hub.modules.auth.domain.exception.NomeInvalidoException;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final String SENHA = "senhaForte123";
    private static final String HASH = "$2a$10$hashgerado";

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private SenhaEncoderPort senhaEncoder;

    private final Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);

    private RegistrarUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarUsuarioService(usuarioRepository, senhaEncoder, clock, true);
    }

    @Test
    void deveRegistrarUsuarioSalvandoOHashDaSenha() {
        when(usuarioRepository.existePorEmail(new Email("eduardo@email.com"))).thenReturn(false);
        when(senhaEncoder.codificar(SENHA)).thenReturn(HASH);
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        UsuarioRegistrado resultado = service.executar(new RegistrarUsuarioComando("Eduardo", "  Eduardo@Email.com ", SENHA));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).salvar(captor.capture());
        Usuario salvo = captor.getValue();

        assertThat(salvo.getSenhaHash()).isEqualTo(HASH).isNotEqualTo(SENHA);
        assertThat(salvo.getEmail().valor()).isEqualTo("eduardo@email.com");
        assertThat(salvo.getNome()).isEqualTo("Eduardo");
        assertThat(salvo.getCriadoEm()).isEqualTo(AGORA);

        assertThat(resultado.id()).isEqualTo(salvo.getId());
        assertThat(resultado.nome()).isEqualTo("Eduardo");
        assertThat(resultado.email()).isEqualTo("eduardo@email.com");
    }

    @Test
    void deveLancarExcecaoQuandoRegistroDesabilitadoSemTocarNasPorts() {
        RegistrarUsuarioService desabilitado = new RegistrarUsuarioService(usuarioRepository, senhaEncoder, clock, false);

        assertThatThrownBy(() -> desabilitado.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", SENHA)))
                .isInstanceOf(RegistroDesabilitadoException.class);

        verifyNoInteractions(usuarioRepository, senhaEncoder);
    }

    @Test
    void deveLancarExcecaoParaEmailInvalidoAntesDeConsultarORepositorio() {
        assertThatThrownBy(() -> service.executar(new RegistrarUsuarioComando("Eduardo", "email-invalido", SENHA)))
                .isInstanceOf(EmailInvalidoException.class);

        verifyNoInteractions(usuarioRepository, senhaEncoder);
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaCadastradoSemCodificarNemSalvar() {
        when(usuarioRepository.existePorEmail(new Email("eduardo@email.com"))).thenReturn(true);

        assertThatThrownBy(() -> service.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", SENHA)))
                .isInstanceOf(EmailJaCadastradoException.class);

        verifyNoInteractions(senhaEncoder);
        verify(usuarioRepository, never()).salvar(any());
    }

    @Test
    void deveLancarExcecaoParaSenhaComMenosDeOitoCaracteres() {
        when(usuarioRepository.existePorEmail(any())).thenReturn(false);

        assertThatThrownBy(() -> service.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", "1234567")))
                .isInstanceOf(SenhaFracaException.class);

        verifyNoInteractions(senhaEncoder);
        verify(usuarioRepository, never()).salvar(any());
    }

    @Test
    void deveLancarExcecaoParaSenhaNula() {
        when(usuarioRepository.existePorEmail(any())).thenReturn(false);

        assertThatThrownBy(() -> service.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", null)))
                .isInstanceOf(SenhaFracaException.class);

        verify(usuarioRepository, never()).salvar(any());
    }

    @Test
    void deveAceitarSenhaComExatamenteOitoCaracteres() {
        when(usuarioRepository.existePorEmail(any())).thenReturn(false);
        when(senhaEncoder.codificar("12345678")).thenReturn(HASH);
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        UsuarioRegistrado resultado = service.executar(new RegistrarUsuarioComando("Eduardo", "eduardo@email.com", "12345678"));

        assertThat(resultado.email()).isEqualTo("eduardo@email.com");
    }

    @Test
    void naoDeveSalvarQuandoNomeForInvalido() {
        when(usuarioRepository.existePorEmail(any())).thenReturn(false);
        when(senhaEncoder.codificar(anyString())).thenReturn(HASH);

        assertThatThrownBy(() -> service.executar(new RegistrarUsuarioComando("   ", "eduardo@email.com", SENHA)))
                .isInstanceOf(NomeInvalidoException.class);

        verify(usuarioRepository, never()).salvar(any());
    }
}
