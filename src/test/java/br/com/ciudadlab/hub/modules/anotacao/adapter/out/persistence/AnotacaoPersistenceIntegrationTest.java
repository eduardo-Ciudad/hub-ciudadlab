package br.com.ciudadlab.hub.modules.anotacao.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;
import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, AnotacaoPersistenceAdapter.class})
class AnotacaoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-20T20:00:00Z");

    @Autowired
    private AnotacaoPersistenceAdapter adapter;

    @Autowired
    private AnotacaoJpaRepository repository;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private EntityManager entityManager;

    private UUID eduardo;
    private UUID outro;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        sincronizar();
    }

    private void sincronizar() {
        entityManager.flush();
        entityManager.clear();
    }

    private Anotacao salvar(UUID usuarioId, String texto, Instant lembrarEm, Instant criadoEm) {
        return adapter.salvar(Anotacao.nova(usuarioId, texto, lembrarEm, criadoEm));
    }

    @Test
    void deveSalvarEBuscarPorId() {
        Anotacao salva = salvar(eduardo, "Estudar Kafka", AGORA.plus(Duration.ofHours(1)), AGORA);
        sincronizar();

        Anotacao encontrada = adapter.buscarPorId(salva.getId()).orElseThrow();

        assertThat(encontrada.getTexto()).isEqualTo("Estudar Kafka");
        assertThat(encontrada.getLembrarEm()).isEqualTo(AGORA.plus(Duration.ofHours(1)));
        assertThat(encontrada.getConcluidaEm()).isNull();
        assertThat(encontrada.isNew()).isFalse();
    }

    @Test
    void deveListarAbertasComLembreteMaisProximoPrimeiroESemLembreteNoFimDasMaisNovas() {
        salvar(eduardo, "Sem lembrete antiga", null, AGORA.minus(Duration.ofDays(2)));
        salvar(eduardo, "Lembrete amanhã", AGORA.plus(Duration.ofDays(1)), AGORA);
        salvar(eduardo, "Sem lembrete nova", null, AGORA.minus(Duration.ofDays(1)));
        salvar(eduardo, "Lembrete em 1 hora", AGORA.plus(Duration.ofHours(1)), AGORA);
        salvar(outro, "Do outro", AGORA.plus(Duration.ofMinutes(5)), AGORA);
        Anotacao concluida = salvar(eduardo, "Concluída", null, AGORA);
        concluida.concluir(AGORA);
        adapter.salvar(concluida);
        sincronizar();

        assertThat(adapter.listarAbertas(eduardo)).extracting(Anotacao::getTexto)
                .containsExactly("Lembrete em 1 hora", "Lembrete amanhã", "Sem lembrete nova", "Sem lembrete antiga");
    }

    @Test
    void deveListarConcluidasDaMaisRecenteParaAMaisAntiga() {
        Anotacao primeira = salvar(eduardo, "Primeira", null, AGORA);
        Anotacao segunda = salvar(eduardo, "Segunda", null, AGORA);
        salvar(eduardo, "Aberta", null, AGORA);
        sincronizar();
        primeira = adapter.buscarPorId(primeira.getId()).orElseThrow();
        primeira.concluir(AGORA.plus(Duration.ofMinutes(1)));
        adapter.salvar(primeira);
        segunda = adapter.buscarPorId(segunda.getId()).orElseThrow();
        segunda.concluir(AGORA.plus(Duration.ofMinutes(2)));
        adapter.salvar(segunda);
        sincronizar();

        assertThat(adapter.listarConcluidas(eduardo)).extracting(Anotacao::getTexto)
                .containsExactly("Segunda", "Primeira");
        assertThat(adapter.listarConcluidas(outro)).isEmpty();
    }

    @Test
    void devePersistirEdicao() {
        Anotacao salva = salvar(eduardo, "Texto antigo", null, AGORA);
        sincronizar();
        Anotacao carregada = adapter.buscarPorId(salva.getId()).orElseThrow();
        carregada.editar("Texto novo", null, AGORA.plus(Duration.ofMinutes(3)));
        adapter.salvar(carregada);
        sincronizar();

        Anotacao editada = adapter.buscarPorId(salva.getId()).orElseThrow();
        assertThat(editada.getTexto()).isEqualTo("Texto novo");
        assertThat(editada.getAtualizadoEm()).isEqualTo(AGORA.plus(Duration.ofMinutes(3)));
    }

    @Test
    void deveExcluir() {
        Anotacao salva = salvar(eduardo, "Excluir", null, AGORA);
        sincronizar();

        adapter.excluir(adapter.buscarPorId(salva.getId()).orElseThrow());
        sincronizar();

        assertThat(repository.findById(salva.getId())).isEmpty();
    }

    @Test
    void excluirUsuarioDeveRemoverAnotacoesEmCascata() {
        Anotacao salva = salvar(eduardo, "Some com o usuário", null, AGORA);
        sincronizar();

        entityManager.createNativeQuery("DELETE FROM usuario WHERE id = :id").setParameter("id", eduardo).executeUpdate();
        sincronizar();

        assertThat(repository.findById(salva.getId())).isEmpty();
    }
}
