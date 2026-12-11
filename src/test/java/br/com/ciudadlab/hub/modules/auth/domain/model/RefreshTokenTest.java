package br.com.ciudadlab.hub.modules.auth.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final Duration VALIDADE = Duration.ofDays(30);
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final String TOKEN_HASH = "a".repeat(64);

    @Test
    void emitirDeveCalcularExpiracaoAPartirDoInstanteEValidade() {
        RefreshToken token = RefreshToken.emitir(USUARIO_ID, TOKEN_HASH, AGORA, VALIDADE);

        assertThat(token.getId()).isNotNull();
        assertThat(token.getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(token.getTokenHash()).isEqualTo(TOKEN_HASH);
        assertThat(token.getExpiraEm()).isEqualTo(AGORA.plus(VALIDADE));
        assertThat(token.isRevogado()).isFalse();
    }

    @Test
    void deveSerValidoAntesDeExpirar() {
        RefreshToken token = RefreshToken.emitir(USUARIO_ID, TOKEN_HASH, AGORA, VALIDADE);

        assertThat(token.estaValido(AGORA)).isTrue();
        assertThat(token.estaValido(AGORA.plus(VALIDADE).minusMillis(1))).isTrue();
    }

    @Test
    void deveSerInvalidoNoInstanteDaExpiracaoEDepois() {
        RefreshToken token = RefreshToken.emitir(USUARIO_ID, TOKEN_HASH, AGORA, VALIDADE);

        assertThat(token.estaValido(AGORA.plus(VALIDADE))).isFalse();
        assertThat(token.estaValido(AGORA.plus(VALIDADE).plusMillis(1))).isFalse();
    }

    @Test
    void deveSerInvalidoDepoisDeRevogadoMesmoDentroDoPrazo() {
        RefreshToken token = RefreshToken.emitir(USUARIO_ID, TOKEN_HASH, AGORA, VALIDADE);

        token.revogar();

        assertThat(token.isRevogado()).isTrue();
        assertThat(token.estaValido(AGORA)).isFalse();
    }

    @Test
    void reconstituirDeveManterOsDadosRecebidos() {
        UUID id = UUID.randomUUID();
        Instant expiraEm = AGORA.plus(VALIDADE);

        RefreshToken token = RefreshToken.reconstituir(id, USUARIO_ID, TOKEN_HASH, expiraEm, true);

        assertThat(token.getId()).isEqualTo(id);
        assertThat(token.getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(token.getTokenHash()).isEqualTo(TOKEN_HASH);
        assertThat(token.getExpiraEm()).isEqualTo(expiraEm);
        assertThat(token.isRevogado()).isTrue();
    }

    @Test
    void emitidoDeveSerConsideradoNovoParaPersistencia() {
        RefreshToken token = RefreshToken.emitir(USUARIO_ID, TOKEN_HASH, AGORA, VALIDADE);

        assertThat(token.isNew()).isTrue();
    }

    @Test
    void reconstituidoNaoDeveSerConsideradoNovoParaPersistencia() {
        RefreshToken token = RefreshToken.reconstituir(UUID.randomUUID(), USUARIO_ID, TOKEN_HASH, AGORA, false);

        assertThat(token.isNew()).isFalse();
    }
}
