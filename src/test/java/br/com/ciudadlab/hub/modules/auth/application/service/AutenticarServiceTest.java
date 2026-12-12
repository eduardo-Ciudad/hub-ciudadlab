package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.CredenciaisInvalidasException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.AutenticarComando;
import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.SenhaEncoderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.UsuarioRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticarServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final Duration VALIDADE_REFRESH = Duration.ofDays(30);
    private static final Email EMAIL = new Email("eduardo@email.com");
    private static final String SENHA = "senhaForte123";
    private static final String HASH_SENHA = "$2a$10$hashdasenha";

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private SenhaEncoderPort senhaEncoder;

    @Mock
    private TokenProviderPort tokenProvider;

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepository;

    private Usuario usuario;
    private AutenticarService service;

    @BeforeEach
    void setUp() {
        usuario = Usuario.novo("Eduardo", EMAIL, HASH_SENHA, AGORA);
        Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);
        EmissorDeTokens emissor = new EmissorDeTokens(tokenProvider, refreshTokenRepository, clock, VALIDADE_REFRESH);
        service = new AutenticarService(usuarioRepository, senhaEncoder, emissor);
    }

    @Test
    void deveAutenticarEEmitirTokensSalvandoHashDoRefresh() {
        when(usuarioRepository.buscarPorEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(senhaEncoder.confere(SENHA, HASH_SENHA)).thenReturn(true);
        when(tokenProvider.gerarAccessToken(usuario.getId())).thenReturn("access-token");
        when(tokenProvider.gerarRefreshToken()).thenReturn("refresh-token");
        when(tokenProvider.calcularHash("refresh-token")).thenReturn("hash-do-refresh");

        TokensEmitidos tokens = service.executar(new AutenticarComando("Eduardo@Email.com", SENHA));

        assertThat(tokens.accessToken()).isEqualTo("access-token");
        assertThat(tokens.refreshToken()).isEqualTo("refresh-token");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).salvar(captor.capture());
        RefreshToken salvo = captor.getValue();

        assertThat(salvo.getUsuarioId()).isEqualTo(usuario.getId());
        assertThat(salvo.getTokenHash()).isEqualTo("hash-do-refresh");
        assertThat(salvo.getExpiraEm()).isEqualTo(AGORA.plus(VALIDADE_REFRESH));
        assertThat(salvo.isRevogado()).isFalse();
    }

    @Test
    void deveLancarCredenciaisInvalidasQuandoEmailNaoExiste() {
        when(usuarioRepository.buscarPorEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(new AutenticarComando("eduardo@email.com", SENHA)))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha inválidos");

        verifyNoInteractions(senhaEncoder, tokenProvider, refreshTokenRepository);
    }

    @Test
    void deveLancarCredenciaisInvalidasQuandoSenhaErrada() {
        when(usuarioRepository.buscarPorEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(senhaEncoder.confere("senhaErrada", HASH_SENHA)).thenReturn(false);

        assertThatThrownBy(() -> service.executar(new AutenticarComando("eduardo@email.com", "senhaErrada")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha inválidos");

        verifyNoInteractions(tokenProvider, refreshTokenRepository);
    }

    @Test
    void deveLancarCredenciaisInvalidasQuandoEmailMalFormatado() {
        assertThatThrownBy(() -> service.executar(new AutenticarComando("nao-e-email", SENHA)))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha inválidos");

        verifyNoInteractions(usuarioRepository, senhaEncoder, tokenProvider, refreshTokenRepository);
    }

    @Test
    void deveLancarCredenciaisInvalidasQuandoSenhaNula() {
        assertThatThrownBy(() -> service.executar(new AutenticarComando("eduardo@email.com", null)))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verifyNoInteractions(usuarioRepository, senhaEncoder, tokenProvider, refreshTokenRepository);
    }

    @Test
    void naoDeveSalvarRefreshTokenQuandoAutenticacaoFalha() {
        when(usuarioRepository.buscarPorEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(senhaEncoder.confere(any(), any())).thenReturn(false);

        assertThatThrownBy(() -> service.executar(new AutenticarComando("eduardo@email.com", SENHA)))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verifyNoInteractions(refreshTokenRepository);
    }
}
