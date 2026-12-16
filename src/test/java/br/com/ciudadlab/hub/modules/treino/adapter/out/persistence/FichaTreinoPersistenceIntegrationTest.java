package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, ExercicioPersistenceAdapter.class,
        FichaTreinoPersistenceAdapter.class})
class FichaTreinoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final Instant DEPOIS = Instant.parse("2026-12-16T15:00:00Z");

    @Autowired
    private FichaTreinoPersistenceAdapter adapter;

    @Autowired
    private FichaTreinoJpaRepository repository;

    @Autowired
    private ExercicioPersistenceAdapter exercicioAdapter;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private EntityManager entityManager;

    private UUID eduardo;
    private UUID outro;
    private UUID ex1;
    private UUID ex2;
    private UUID ex3;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        List<UUID> peito = exercicioAdapter.listarVisiveis(eduardo,
                        new FiltroExercicios(null, GrupoMuscular.PEITO, null), 0, 3)
                .itens().stream().map(Exercicio::getId).toList();
        ex1 = peito.get(0);
        ex2 = peito.get(1);
        ex3 = peito.get(2);
        sincronizar();
    }

    private void sincronizar() {
        entityManager.flush();
        entityManager.clear();
    }

    private FichaTreino salvar(UUID usuarioId, String letra, List<UUID> exercicios) {
        FichaTreino ficha = adapter.salvar(FichaTreino.nova(usuarioId, letra, "Treino " + letra, null, exercicios,
                AGORA));
        sincronizar();
        return ficha;
    }

    @Test
    void salvaECarregaComExerciciosNaOrdem() {
        FichaTreino salva = salvar(eduardo, "A", List.of(ex3, ex1, ex2));

        FichaTreino carregada = adapter.buscarPorId(salva.getId()).orElseThrow();

        assertThat(carregada.isNew()).isFalse();
        assertThat(carregada.getLetra()).isEqualTo("A");
        assertThat(carregada.getTitulo()).isEqualTo("Treino A");
        assertThat(carregada.isAtiva()).isTrue();
        assertThat(carregada.exercicioIds()).containsExactly(ex3, ex1, ex2);
    }

    @Test
    void reordenarTrocandoPosicoesNaoViolaRestricoes() {
        FichaTreino salva = salvar(eduardo, "A", List.of(ex1, ex2, ex3));

        FichaTreino carregada = adapter.buscarPorId(salva.getId()).orElseThrow();
        carregada.editar("A", "Treino A", null, List.of(ex3, ex2, ex1), DEPOIS);
        adapter.salvar(carregada);
        repository.flush();
        sincronizar();

        assertThat(adapter.buscarPorId(salva.getId()).orElseThrow().exercicioIds()).containsExactly(ex3, ex2, ex1);
    }

    @Test
    void editarComMenosExerciciosRemoveOsQueSairam() {
        FichaTreino salva = salvar(eduardo, "A", List.of(ex1, ex2, ex3));

        FichaTreino carregada = adapter.buscarPorId(salva.getId()).orElseThrow();
        carregada.editar("A", "Treino A", null, List.of(ex2), DEPOIS);
        adapter.salvar(carregada);
        sincronizar();

        assertThat(adapter.buscarPorId(salva.getId()).orElseThrow().exercicioIds()).containsExactly(ex2);
        Number linhas = (Number) entityManager.createNativeQuery(
                        "SELECT count(*) FROM ficha_treino_exercicio WHERE ficha_id = :id")
                .setParameter("id", salva.getId())
                .getSingleResult();
        assertThat(linhas.intValue()).isEqualTo(1);
    }

    @Test
    void listaSoAsAtivasDoUsuarioOrdenadasPelaLetra() {
        salvar(eduardo, "C", List.of(ex1));
        salvar(eduardo, "A", List.of(ex1, ex2));
        FichaTreino b = salvar(eduardo, "B", List.of(ex3));
        salvar(outro, "A", List.of(ex1));

        FichaTreino carregadaB = adapter.buscarPorId(b.getId()).orElseThrow();
        carregadaB.desativar(DEPOIS);
        adapter.salvar(carregadaB);
        sincronizar();

        List<FichaTreino> fichas = adapter.listarAtivasPorUsuario(eduardo);

        assertThat(fichas).extracting(FichaTreino::getLetra).containsExactly("A", "C");
        assertThat(fichas.get(0).exercicioIds()).containsExactly(ex1, ex2);
    }

    @Test
    void letraEmUsoConsideraSoFichasAtivasDoUsuario() {
        FichaTreino a = salvar(eduardo, "A", List.of(ex1));

        assertThat(adapter.existeAtivaComLetra(eduardo, "A")).isTrue();
        assertThat(adapter.existeAtivaComLetra(outro, "A")).isFalse();
        assertThat(adapter.existeAtivaComLetraEmOutra(eduardo, "A", a.getId())).isFalse();
        assertThat(adapter.existeAtivaComLetraEmOutra(eduardo, "A", UUID.randomUUID())).isTrue();
    }

    @Test
    void desativarLiberaALetra() {
        FichaTreino a = salvar(eduardo, "A", List.of(ex1));

        FichaTreino carregada = adapter.buscarPorId(a.getId()).orElseThrow();
        carregada.desativar(DEPOIS);
        adapter.salvar(carregada);
        sincronizar();

        assertThat(adapter.existeAtivaComLetra(eduardo, "A")).isFalse();
        salvar(eduardo, "A", List.of(ex2));
        assertThat(adapter.listarAtivasPorUsuario(eduardo)).hasSize(1);
    }

    @Test
    void indiceUnicoBarraDuasFichasAtivasComAMesmaLetra() {
        salvar(eduardo, "A", List.of(ex1));

        adapter.salvar(FichaTreino.nova(eduardo, "A", "Outra", null, List.of(ex2), AGORA));

        assertThatThrownBy(() -> repository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void bancoBarraLetraForaDoPadrao() {
        assertThatThrownBy(() -> entityManager.createNativeQuery(
                        "INSERT INTO ficha_treino (usuario_id, letra, titulo) VALUES (:usuario, 'a', 'x')")
                .setParameter("usuario", eduardo)
                .executeUpdate())
                .hasStackTraceContaining("ck_ficha_treino_letra");
    }

    @Test
    void bancoBarraExercicioInexistenteNaFicha() {
        adapter.salvar(FichaTreino.nova(eduardo, "A", "Treino A", null, List.of(UUID.randomUUID()), AGORA));

        assertThatThrownBy(() -> repository.flush()).isInstanceOf(DataIntegrityViolationException.class);
    }
}
