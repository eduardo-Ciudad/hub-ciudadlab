package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.RefreshToken;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, RefreshTokenPersistenceAdapter.class})
class RefreshTokenPersistenceAdapterIntegrationTest {

    private static final Instant AGORA = Instant.now().truncatedTo(ChronoUnit.MICROS);
    private static final Duration VALIDADE = Duration.ofDays(30);

    @Autowired
    private RefreshTokenPersistenceAdapter adapter;

    @Autowired
    private RefreshTokenJpaRepository repository;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private UsuarioJpaRepository usuarioRepository;

    private Usuario eduardo;
    private Usuario outro;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA));
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA));
        usuarioRepository.flush();
    }

    @Test
    void deveSalvarEBuscarPorHash() {
        RefreshToken token = RefreshToken.emitir(eduardo.getId(), "a".repeat(64), AGORA, VALIDADE);

        adapter.salvar(token);
        repository.flush();

        RefreshToken encontrado = adapter.buscarPorHash("a".repeat(64)).orElseThrow();

        assertThat(encontrado.getId()).isEqualTo(token.getId());
        assertThat(encontrado.getUsuarioId()).isEqualTo(eduardo.getId());
        assertThat(encontrado.getExpiraEm()).isEqualTo(AGORA.plus(VALIDADE));
        assertThat(encontrado.isRevogado()).isFalse();
    }

    @Test
    void deveRetornarVazioParaHashInexistente() {
        assertThat(adapter.buscarPorHash("b".repeat(64))).isEmpty();
    }

    @Test
    void revogarESalvarDeveAtualizarALinhaSemDuplicar() {
        RefreshToken token = adapter.salvar(RefreshToken.emitir(eduardo.getId(), "a".repeat(64), AGORA, VALIDADE));
        repository.flush();

        token.revogar();
        adapter.salvar(token);
        repository.flush();

        assertThat(repository.count()).isEqualTo(1);
        assertThat(adapter.buscarPorHash("a".repeat(64)).orElseThrow().isRevogado()).isTrue();
    }

    @Test
    void revogarTodosDoUsuarioDeveAfetarSomenteOsTokensDele() {
        adapter.salvar(RefreshToken.emitir(eduardo.getId(), "a".repeat(64), AGORA, VALIDADE));
        adapter.salvar(RefreshToken.emitir(eduardo.getId(), "b".repeat(64), AGORA, VALIDADE));
        adapter.salvar(RefreshToken.emitir(outro.getId(), "c".repeat(64), AGORA, VALIDADE));
        repository.flush();

        adapter.revogarTodosDoUsuario(eduardo.getId());

        assertThat(adapter.buscarPorHash("a".repeat(64)).orElseThrow().isRevogado()).isTrue();
        assertThat(adapter.buscarPorHash("b".repeat(64)).orElseThrow().isRevogado()).isTrue();
        assertThat(adapter.buscarPorHash("c".repeat(64)).orElseThrow().isRevogado()).isFalse();
    }

    @Test
    void naoDevePermitirTokenDeUsuarioInexistente() {
        adapter.salvar(RefreshToken.emitir(UUID.randomUUID(), "d".repeat(64), AGORA, VALIDADE));

        assertThatThrownBy(() -> repository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }
}
