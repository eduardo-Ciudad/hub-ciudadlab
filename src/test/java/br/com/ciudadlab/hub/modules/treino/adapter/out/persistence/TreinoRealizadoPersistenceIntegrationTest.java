package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.sessao.adapter.out.persistence.SessaoPersistenceAdapter;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SerieAnterior;
import br.com.ciudadlab.hub.modules.treino.application.port.out.UltimaExecucao;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaDoTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieExecutada;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieRealizada;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import br.com.ciudadlab.hub.support.PostgresTestcontainersConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, SessaoPersistenceAdapter.class,
        ExercicioPersistenceAdapter.class, FichaTreinoPersistenceAdapter.class,
        TreinoRealizadoPersistenceAdapter.class})
class TreinoRealizadoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2026-12-15T23:00:00Z");
    private static final Instant SEMANA_PASSADA = Instant.parse("2026-12-08T19:00:00Z");
    private static final Instant HOJE = Instant.parse("2026-12-15T19:00:00Z");

    @Autowired
    private TreinoRealizadoPersistenceAdapter adapter;

    @Autowired
    private SessaoPersistenceAdapter sessaoAdapter;

    @Autowired
    private ExercicioPersistenceAdapter exercicioAdapter;

    @Autowired
    private FichaTreinoPersistenceAdapter fichaAdapter;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private EntityManager entityManager;

    private UUID eduardo;
    private UUID outro;
    private UUID supino;
    private UUID crucifixo;
    private UUID peck;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        List<UUID> peito = exercicioAdapter.listarVisiveis(eduardo,
                        new FiltroExercicios(null, GrupoMuscular.PEITO, null), 0, 3)
                .itens().stream().map(Exercicio::getId).toList();
        supino = peito.get(0);
        crucifixo = peito.get(1);
        peck = peito.get(2);
        sincronizar();
    }

    private void sincronizar() {
        entityManager.flush();
        entityManager.clear();
    }

    private UUID sessao(UUID usuarioId, Instant inicio) {
        UUID id = UUID.randomUUID();
        sessaoAdapter.salvar(Sessao.registrar(id, usuarioId, null, TipoSessao.ACADEMIA, "Treino", inicio,
                inicio.plusSeconds(3600), null, null, null, AGORA));
        return id;
    }

    private static ExercicioExecutado exercicio(UUID id, int repeticoes, String carga, int series) {
        return new ExercicioExecutado(id, java.util.Collections.nCopies(series,
                new SerieExecutada(repeticoes, carga == null ? null : new BigDecimal(carga))));
    }

    private TreinoRealizado treino(UUID usuarioId, Instant inicio, FichaDoTreino ficha,
                                   ExercicioExecutado... exercicios) {
        UUID sessaoId = sessao(usuarioId, inicio);
        TreinoRealizado salvo = adapter.salvar(TreinoRealizado.registrar(sessaoId, usuarioId, ficha,
                List.of(exercicios), AGORA));
        sincronizar();
        return salvo;
    }

    @Test
    void salvaECarregaAsSeriesNaOrdemComCarga() {
        FichaTreino ficha = fichaAdapter.salvar(FichaTreino.nova(eduardo, "A", "Peito", null,
                List.of(supino, crucifixo), AGORA));
        TreinoRealizado salvo = treino(eduardo, HOJE, FichaDoTreino.de(ficha),
                exercicio(crucifixo, 12, "14.5", 2), exercicio(supino, 10, "40", 3));

        TreinoRealizado carregado = adapter.buscarPorSessaoId(salvo.getSessaoId()).orElseThrow();

        assertThat(carregado.isNew()).isFalse();
        assertThat(carregado.getFichaId()).isEqualTo(ficha.getId());
        assertThat(carregado.getFichaLetra()).isEqualTo("A");
        assertThat(carregado.exercicioIds()).containsExactly(crucifixo, supino);
        assertThat(carregado.seriesDe(supino)).extracting(SerieRealizada::getNumero)
                .containsExactly((short) 1, (short) 2, (short) 3);
        assertThat(carregado.seriesDe(crucifixo).getFirst().getCargaKg()).isEqualByComparingTo("14.50");
        assertThat(carregado.volumeKg()).isEqualByComparingTo("1548");
    }

    @Test
    void cargaVaziaEPersistidaComoNula() {
        TreinoRealizado salvo = treino(eduardo, HOJE, null, exercicio(supino, 15, null, 1));

        assertThat(adapter.buscarPorSessaoId(salvo.getSessaoId()).orElseThrow().seriesDe(supino).getFirst()
                .getCargaKg()).isNull();
    }

    @Test
    void ultimasExecucoesPegaASessaoMaisRecenteDeCadaExercicio() {
        treino(eduardo, SEMANA_PASSADA, null, exercicio(supino, 10, "40", 3), exercicio(crucifixo, 12, "12", 2));
        treino(eduardo, HOJE, null, exercicio(supino, 8, "45", 2));
        treino(outro, HOJE.plusSeconds(7200), null, exercicio(supino, 5, "100", 1));

        List<UltimaExecucao> ultimas = adapter.ultimasExecucoes(eduardo, List.of(supino, crucifixo, peck));

        assertThat(ultimas).hasSize(2);
        UltimaExecucao doSupino = ultimas.stream().filter(u -> u.exercicioId().equals(supino)).findFirst()
                .orElseThrow();
        assertThat(doSupino.data()).isEqualTo(HOJE);
        assertThat(doSupino.series()).extracting(SerieAnterior::numero).containsExactly(1, 2);
        assertThat(doSupino.series()).extracting(SerieAnterior::repeticoes).containsExactly(8, 8);
        assertThat(doSupino.series().getFirst().cargaKg()).isEqualByComparingTo("45");

        UltimaExecucao doCrucifixo = ultimas.stream().filter(u -> u.exercicioId().equals(crucifixo)).findFirst()
                .orElseThrow();
        assertThat(doCrucifixo.data()).isEqualTo(SEMANA_PASSADA);
        assertThat(doCrucifixo.series()).hasSize(2);
    }

    @Test
    void ultimasExecucoesSemHistoricoDevolveVazio() {
        assertThat(adapter.ultimasExecucoes(eduardo, List.of(supino))).isEmpty();
        assertThat(adapter.ultimasExecucoes(eduardo, List.of())).isEmpty();
    }

    @Test
    void apagarASessaoApagaOTreinoEAsSeries() {
        TreinoRealizado salvo = treino(eduardo, HOJE, null, exercicio(supino, 10, "40", 3));

        Sessao sessao = sessaoAdapter.buscarPorId(salvo.getSessaoId()).orElseThrow();
        sessaoAdapter.excluir(sessao);
        sincronizar();

        assertThat(adapter.buscarPorSessaoId(salvo.getSessaoId())).isEmpty();
        Number series = (Number) entityManager.createNativeQuery(
                        "SELECT count(*) FROM serie_realizada WHERE sessao_id = :id")
                .setParameter("id", salvo.getSessaoId())
                .getSingleResult();
        assertThat(series.intValue()).isZero();
    }

    @Test
    void bancoBarraRepeticoesForaDoIntervalo() {
        TreinoRealizado salvo = treino(eduardo, HOJE, null, exercicio(supino, 10, "40", 1));

        assertThatThrownBy(() -> entityManager.createNativeQuery(
                        "UPDATE serie_realizada SET repeticoes = 0 WHERE sessao_id = :id")
                .setParameter("id", salvo.getSessaoId())
                .executeUpdate())
                .hasStackTraceContaining("ck_serie_realizada_repeticoes");
    }

    @Test
    void bancoBarraCargaAcimaDoLimite() {
        TreinoRealizado salvo = treino(eduardo, HOJE, null, exercicio(supino, 10, "40", 1));

        assertThatThrownBy(() -> entityManager.createNativeQuery(
                        "UPDATE serie_realizada SET carga_kg = 1000.01 WHERE sessao_id = :id")
                .setParameter("id", salvo.getSessaoId())
                .executeUpdate())
                .hasStackTraceContaining("ck_serie_realizada_carga");
    }

    @Test
    void bancoExigeSessaoParaOTreino() {
        adapter.salvar(TreinoRealizado.registrar(UUID.randomUUID(), eduardo, null,
                List.of(exercicio(supino, 10, "40", 1)), AGORA));

        assertThatThrownBy(() -> entityManager.flush())
                .hasStackTraceContaining("fk_treino_realizado_sessao");
    }
}
