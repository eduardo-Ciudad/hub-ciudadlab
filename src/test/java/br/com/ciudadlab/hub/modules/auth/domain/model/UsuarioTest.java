package br.com.ciudadlab.hub.modules.auth.domain.model;

import br.com.ciudadlab.hub.modules.auth.domain.exception.NomeInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T10:00:00Z");
    private static final Email EMAIL = new Email("eduardo@email.com");
    private static final String SENHA_HASH = "$2a$10$hashqualquer";

    @Test
    void novoDeveGerarIdEUsarInstanteRecebido() {
        Usuario usuario = Usuario.novo("Eduardo", EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.getId()).isNotNull();
        assertThat(usuario.getNome()).isEqualTo("Eduardo");
        assertThat(usuario.getEmail()).isEqualTo(EMAIL);
        assertThat(usuario.getSenhaHash()).isEqualTo(SENHA_HASH);
        assertThat(usuario.getCriadoEm()).isEqualTo(AGORA);
    }

    @Test
    void novoDeveGerarIdsDiferentes() {
        Usuario primeiro = Usuario.novo("Eduardo", EMAIL, SENHA_HASH, AGORA);
        Usuario segundo = Usuario.novo("Eduardo", EMAIL, SENHA_HASH, AGORA);

        assertThat(primeiro.getId()).isNotEqualTo(segundo.getId());
    }

    @Test
    void novoDeveRemoverEspacosDoNome() {
        Usuario usuario = Usuario.novo("  Eduardo  ", EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.getNome()).isEqualTo("Eduardo");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarNomeVazio(String nome) {
        assertThatThrownBy(() -> Usuario.novo(nome, EMAIL, SENHA_HASH, AGORA))
                .isInstanceOf(NomeInvalidoException.class);
    }

    @Test
    void deveAceitarNomeComCemCaracteres() {
        Usuario usuario = Usuario.novo("a".repeat(100), EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.getNome()).hasSize(100);
    }

    @Test
    void deveRejeitarNomeComMaisDeCemCaracteres() {
        assertThatThrownBy(() -> Usuario.novo("a".repeat(101), EMAIL, SENHA_HASH, AGORA))
                .isInstanceOf(NomeInvalidoException.class);
    }

    @Test
    void deveRejeitarEmailOuSenhaHashNulos() {
        assertThatThrownBy(() -> Usuario.novo("Eduardo", null, SENHA_HASH, AGORA))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Usuario.novo("Eduardo", EMAIL, null, AGORA))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void reconstituirDeveManterOsDadosRecebidos() {
        UUID id = UUID.randomUUID();

        Usuario usuario = Usuario.reconstituir(id, "Eduardo", EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.getId()).isEqualTo(id);
        assertThat(usuario.getNome()).isEqualTo("Eduardo");
        assertThat(usuario.getEmail()).isEqualTo(EMAIL);
        assertThat(usuario.getSenhaHash()).isEqualTo(SENHA_HASH);
        assertThat(usuario.getCriadoEm()).isEqualTo(AGORA);
    }

    @Test
    void novoDeveSerConsideradoNovoParaPersistencia() {
        Usuario usuario = Usuario.novo("Eduardo", EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.isNew()).isTrue();
    }

    @Test
    void reconstituidoNaoDeveSerConsideradoNovoParaPersistencia() {
        Usuario usuario = Usuario.reconstituir(UUID.randomUUID(), "Eduardo", EMAIL, SENHA_HASH, AGORA);

        assertThat(usuario.isNew()).isFalse();
    }
}
