package br.com.ciudadlab.hub.modules.auth.application.service;

import br.com.ciudadlab.hub.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import br.com.ciudadlab.hub.modules.auth.application.port.out.TokenProviderPort;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LogoutServiceTest {

    private static final Instant EXPIRA_EM = Instant.parse("2027-01-10T10:00:00Z");

    @Mock
    private TokenProviderPort tokenProvider;

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepository;

    private LogoutService service;

    @BeforeEach
    void setUp() {
        service = new LogoutService(tokenProvider, refreshTokenRepository);
    }

    @Test
    void deveRevogarESalvarOToken() {
        RefreshToken token = RefreshToken.reconstituir(UUID.randomUUID(), UUID.randomUUID(), "hash", EXPIRA_EM, false);
        when(tokenProvider.calcularHash("refresh")).thenReturn("hash");
        when(refreshTokenRepository.buscarPorHash("hash")).thenReturn(Optional.of(token));

        service.executar("refresh");

        assertThat(token.isRevogado()).isTrue();
        verify(refreshTokenRepository).salvar(token);
    }

    @Test
    void naoDeveLancarExcecaoParaTokenDesconhecido() {
        when(tokenProvider.calcularHash("desconhecido")).thenReturn("hash-desconhecido");
        when(refreshTokenRepository.buscarPorHash("hash-desconhecido")).thenReturn(Optional.empty());

        assertThatCode(() -> service.executar("desconhecido")).doesNotThrowAnyException();

        verify(refreshTokenRepository, never()).salvar(any());
    }

    @Test
    void naoDeveSalvarNovamenteTokenJaRevogado() {
        RefreshToken revogado = RefreshToken.reconstituir(UUID.randomUUID(), UUID.randomUUID(), "hash", EXPIRA_EM, true);
        when(tokenProvider.calcularHash("refresh")).thenReturn("hash");
        when(refreshTokenRepository.buscarPorHash("hash")).thenReturn(Optional.of(revogado));

        assertThatCode(() -> service.executar("refresh")).doesNotThrowAnyException();

        verify(refreshTokenRepository, never()).salvar(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveIgnorarTokenVazio(String token) {
        assertThatCode(() -> service.executar(token)).doesNotThrowAnyException();

        verifyNoInteractions(tokenProvider, refreshTokenRepository);
    }
}
