package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.exception.RefreshTokenInvalidoException;
import br.com.ciudadlab.hub.modules.auth.application.port.in.TokensEmitidos;
import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RenovarTokenServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final Duration VALIDADE_REFRESH = Duration.ofDays(30);
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TokenProviderPort tokenProvider;

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepository;

    private RenovarTokenService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(AGORA, ZoneOffset.UTC);
        EmissorDeTokens emissor = new EmissorDeTokens(tokenProvider, refreshTokenRepository, clock, VALIDADE_REFRESH);
        service = new RenovarTokenService(tokenProvider, refreshTokenRepository, emissor, clock);
    }

    @Test
    void deveRevogarTokenAtualEEmitirNovoPar() {
        RefreshToken atual = RefreshToken.reconstituir(UUID.randomUUID(), USUARIO_ID, "hash-antigo", AGORA.plus(Duration.ofDays(1)), false);
        when(tokenProvider.calcularHash("refresh-antigo")).thenReturn("hash-antigo");
        when(refreshTokenRepository.buscarPorHash("hash-antigo")).thenReturn(Optional.of(atual));
        when(tokenProvider.gerarAccessToken(USUARIO_ID)).thenReturn("novo-access");
        when(tokenProvider.gerarRefreshToken()).thenReturn("novo-refresh");
        when(tokenProvider.calcularHash("novo-refresh")).thenReturn("hash-novo");

        TokensEmitidos tokens = service.executar("refresh-antigo");

        assertThat(tokens.accessToken()).isEqualTo("novo-access");
        assertThat(tokens.refreshToken()).isEqualTo("novo-refresh");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository, times(2)).salvar(captor.capture());
        List<RefreshToken> salvos = captor.getAllValues();

        assertThat(salvos.get(0)).isSameAs(atual);
        assertThat(salvos.get(0).isRevogado()).isTrue();

        assertThat(salvos.get(1).getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(salvos.get(1).getTokenHash()).isEqualTo("hash-novo");
        assertThat(salvos.get(1).getExpiraEm()).isEqualTo(AGORA.plus(VALIDADE_REFRESH));
        assertThat(salvos.get(1).isRevogado()).isFalse();
    }

    @Test
    void deveLancarExcecaoParaTokenDesconhecido() {
        when(tokenProvider.calcularHash("desconhecido")).thenReturn("hash-desconhecido");
        when(refreshTokenRepository.buscarPorHash("hash-desconhecido")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar("desconhecido"))
                .isInstanceOf(RefreshTokenInvalidoException.class);

        verify(refreshTokenRepository, never()).salvar(any());
        verify(tokenProvider, never()).gerarAccessToken(any());
    }

    @Test
    void deveLancarExcecaoParaTokenExpiradoSemRevogarOsDemais() {
        RefreshToken expirado = RefreshToken.reconstituir(UUID.randomUUID(), USUARIO_ID, "hash-expirado", AGORA, false);
        when(tokenProvider.calcularHash("expirado")).thenReturn("hash-expirado");
        when(refreshTokenRepository.buscarPorHash("hash-expirado")).thenReturn(Optional.of(expirado));

        assertThatThrownBy(() -> service.executar("expirado"))
                .isInstanceOf(RefreshTokenInvalidoException.class);

        verify(refreshTokenRepository, never()).salvar(any());
        verify(refreshTokenRepository, never()).revogarTodosDoUsuario(any());
        verify(tokenProvider, never()).gerarAccessToken(any());
    }

    @Test
    void deveRevogarTodosOsTokensDoUsuarioQuandoTokenRevogadoForReutilizado() {
        RefreshToken revogado = RefreshToken.reconstituir(UUID.randomUUID(), USUARIO_ID, "hash-revogado", AGORA.plus(Duration.ofDays(1)), true);
        when(tokenProvider.calcularHash("revogado")).thenReturn("hash-revogado");
        when(refreshTokenRepository.buscarPorHash("hash-revogado")).thenReturn(Optional.of(revogado));

        assertThatThrownBy(() -> service.executar("revogado"))
                .isInstanceOf(RefreshTokenInvalidoException.class);

        verify(refreshTokenRepository).revogarTodosDoUsuario(USUARIO_ID);
        verify(refreshTokenRepository, never()).salvar(any());
        verify(tokenProvider, never()).gerarAccessToken(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveLancarExcecaoParaTokenVazioSemConsultarNada(String token) {
        assertThatThrownBy(() -> service.executar(token))
                .isInstanceOf(RefreshTokenInvalidoException.class);

        verifyNoInteractions(tokenProvider, refreshTokenRepository);
    }
}
