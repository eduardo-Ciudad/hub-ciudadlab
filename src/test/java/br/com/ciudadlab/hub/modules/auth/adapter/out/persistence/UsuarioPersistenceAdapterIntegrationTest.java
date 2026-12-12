package br.com.ciudadlab.hub.modules.auth.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class})
class UsuarioPersistenceAdapterIntegrationTest {

    private static final Instant AGORA = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @Autowired
    private UsuarioPersistenceAdapter adapter;

    @Autowired
    private UsuarioJpaRepository repository;

    @Test
    void deveSalvarEBuscarPorEmail() {
        Usuario usuario = Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA);

        adapter.salvar(usuario);
        repository.flush();

        Optional<Usuario> encontrado = adapter.buscarPorEmail(new Email("Eduardo@Email.com"));

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getId()).isEqualTo(usuario.getId());
        assertThat(encontrado.get().getNome()).isEqualTo("Eduardo");
        assertThat(encontrado.get().getEmail().valor()).isEqualTo("eduardo@email.com");
        assertThat(encontrado.get().getSenhaHash()).isEqualTo("hash");
        assertThat(encontrado.get().getCriadoEm()).isEqualTo(AGORA);
    }

    @Test
    void deveBuscarPorId() {
        Usuario usuario = adapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA));
        repository.flush();

        assertThat(adapter.buscarPorId(usuario.getId())).isPresent();
        assertThat(adapter.buscarPorId(UUID.randomUUID())).isEmpty();
    }

    @Test
    void deveRetornarVazioParaEmailInexistente() {
        assertThat(adapter.buscarPorEmail(new Email("ninguem@email.com"))).isEmpty();
    }

    @Test
    void deveInformarSeEmailExiste() {
        adapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA));
        repository.flush();

        assertThat(adapter.existePorEmail(new Email("eduardo@email.com"))).isTrue();
        assertThat(adapter.existePorEmail(new Email("outro@email.com"))).isFalse();
    }

    @Test
    void naoDevePermitirDoisUsuariosComOMesmoEmail() {
        adapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA));
        repository.flush();

        adapter.salvar(Usuario.novo("Outro", new Email("eduardo@email.com"), "hash", AGORA));

        assertThatThrownBy(() -> repository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }
}
