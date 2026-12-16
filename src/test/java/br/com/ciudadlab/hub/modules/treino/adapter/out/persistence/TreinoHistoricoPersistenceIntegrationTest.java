package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.auth.adapter.out.persistence.UsuarioPersistenceAdapter;
import br.com.ciudadlab.hub.modules.auth.domain.model.Email;
import br.com.ciudadlab.hub.modules.auth.domain.model.Usuario;
import br.com.ciudadlab.hub.modules.sessao.adapter.out.persistence.SessaoPersistenceAdapter;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FiltroExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieExecutada;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ForcaEstimada;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;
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
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({PostgresTestcontainersConfig.class, UsuarioPersistenceAdapter.class, SessaoPersistenceAdapter.class,
        ExercicioPersistenceAdapter.class, TreinoRealizadoPersistenceAdapter.class})
class TreinoHistoricoPersistenceIntegrationTest {

    private static final Instant AGORA = Instant.parse("2027-01-15T12:00:00Z");
    private static final Instant PRIMEIRO_DE_DEZEMBRO = Instant.parse("2026-12-01T03:00:00Z");
    private static final Instant PRIMEIRO_DE_JANEIRO = Instant.parse("2027-01-01T03:00:00Z");

    @Autowired
    private TreinoRealizadoPersistenceAdapter adapter;

    @Autowired
    private SessaoPersistenceAdapter sessaoAdapter;

    @Autowired
    private ExercicioPersistenceAdapter exercicioAdapter;

    @Autowired
    private UsuarioPersistenceAdapter usuarioAdapter;

    @Autowired
    private EntityManager entityManager;

    private UUID eduardo;
    private UUID outro;
    private UUID supino;
    private UUID crucifixo;

    @BeforeEach
    void setUp() {
        eduardo = usuarioAdapter.salvar(Usuario.novo("Eduardo", new Email("eduardo@email.com"), "hash", AGORA)).getId();
        outro = usuarioAdapter.salvar(Usuario.novo("Outro", new Email("outro@email.com"), "hash", AGORA)).getId();
        List<UUID> peito = exercicioAdapter.listarVisiveis(eduardo,
                        new FiltroExercicios(null, GrupoMuscular.PEITO, null), 0, 2)
                .itens().stream().map(Exercicio::getId).toList();
        supino = peito.get(0);
        crucifixo = peito.get(1);
        entityManager.flush();
        entityManager.clear();
    }

    private UUID treino(UUID usuarioId, String inicio, int duracao, ExercicioExecutado... exercicios) {
        UUID sessaoId = UUID.randomUUID();
        Instant comeco = Instant.parse(inicio);
        sessaoAdapter.salvar(Sessao.registrar(sessaoId, usuarioId, null, TipoSessao.ACADEMIA, "Treino", comeco,
                comeco.plusSeconds(duracao), duracao, null, null, AGORA));
        adapter.salvar(TreinoRealizado.registrar(sessaoId, usuarioId, null, List.of(exercicios), AGORA));
        entityManager.flush();
        entityManager.clear();
        return sessaoId;
    }

    private static ExercicioExecutado exercicio(UUID id, SerieExecutada... series) {
        return new ExercicioExecutado(id, List.of(series));
    }

    private static SerieExecutada serie(int repeticoes, String carga) {
        return new SerieExecutada(repeticoes, carga == null ? null : new BigDecimal(carga));
    }

    @Test
    void seriesNoPeriodoRespeitamAViradaDoMesNoFusoDeSaoPaulo() {
        UUID noiteDe30 = treino(eduardo, "2026-12-01T01:30:00Z", 3600, exercicio(supino, serie(10, "40")));
        UUID primeiroDia = treino(eduardo, "2026-12-01T10:00:00Z", 2700,
                exercicio(crucifixo, serie(12, "14"), serie(10, null)),
                exercicio(supino, serie(8, "50")));
        UUID ultimaNoite = treino(eduardo, "2027-01-01T02:30:00Z", 3600, exercicio(supino, serie(5, "60")));
        treino(outro, "2026-12-10T10:00:00Z", 3600, exercicio(supino, serie(1, "200")));

        List<SerieDoHistorico> dezembro = adapter.seriesNoPeriodo(eduardo, PRIMEIRO_DE_DEZEMBRO, PRIMEIRO_DE_JANEIRO,
                null);

        assertThat(dezembro).extracting(SerieDoHistorico::sessaoId)
                .containsExactly(primeiroDia, primeiroDia, primeiroDia, ultimaNoite)
                .doesNotContain(noiteDe30);
        assertThat(dezembro).extracting(SerieDoHistorico::exercicioId)
                .containsExactly(crucifixo, crucifixo, supino, supino);
        SerieDoHistorico primeira = dezembro.getFirst();
        assertThat(primeira.inicio()).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"));
        assertThat(primeira.duracaoSegundos()).isEqualTo(2700);
        assertThat(primeira.repeticoes()).isEqualTo(12);
        assertThat(primeira.cargaKg()).isEqualByComparingTo("14");
        assertThat(dezembro.get(1).cargaKg()).isNull();
    }

    @Test
    void seriesNoPeriodoFiltraPorExercicio() {
        treino(eduardo, "2026-12-05T10:00:00Z", 3600,
                exercicio(supino, serie(10, "40")), exercicio(crucifixo, serie(12, "14")));

        List<SerieDoHistorico> soSupino = adapter.seriesNoPeriodo(eduardo, PRIMEIRO_DE_DEZEMBRO, PRIMEIRO_DE_JANEIRO,
                supino);

        assertThat(soSupino).singleElement().satisfies(serie -> assertThat(serie.exercicioId()).isEqualTo(supino));
    }

    @Test
    void melhorForcaAntesBateComOCalculoEmJavaEIgnoraOQueNaoConta() {
        treino(eduardo, "2026-11-05T10:00:00Z", 3600,
                exercicio(supino, serie(10, "40"), serie(9, "42.5"), serie(20, "60")),
                exercicio(crucifixo, serie(12, null)));
        treino(eduardo, "2026-11-20T10:00:00Z", 3600, exercicio(crucifixo, serie(9, "14.5")));
        treino(eduardo, "2026-12-05T10:00:00Z", 3600, exercicio(supino, serie(1, "100")));
        treino(outro, "2026-11-05T10:00:00Z", 3600, exercicio(supino, serie(1, "200")));

        Map<UUID, BigDecimal> melhores = adapter.melhorForcaAntes(eduardo, PRIMEIRO_DE_DEZEMBRO);

        BigDecimal esperadoSupino = ForcaEstimada.de(9, new BigDecimal("42.5")).orElseThrow();
        BigDecimal esperadoCrucifixo = ForcaEstimada.de(9, new BigDecimal("14.5")).orElseThrow();
        assertThat(melhores).containsOnlyKeys(supino, crucifixo);
        assertThat(melhores.get(supino)).isEqualByComparingTo(esperadoSupino).isEqualByComparingTo("55.3");
        assertThat(melhores.get(crucifixo)).isEqualByComparingTo(esperadoCrucifixo).isEqualByComparingTo("18.9");
    }

    @Test
    void semHistoricoDevolveVazio() {
        assertThat(adapter.seriesNoPeriodo(eduardo, PRIMEIRO_DE_DEZEMBRO, PRIMEIRO_DE_JANEIRO, null)).isEmpty();
        assertThat(adapter.melhorForcaAntes(eduardo, PRIMEIRO_DE_DEZEMBRO)).isEmpty();
    }
}
