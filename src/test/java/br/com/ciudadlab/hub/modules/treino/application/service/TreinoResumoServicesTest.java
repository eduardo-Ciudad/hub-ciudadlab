package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.PontoDeEvolucao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TreinoResumoServicesTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant CRIACAO = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant PRIMEIRO_DE_DEZEMBRO = Instant.parse("2026-12-01T03:00:00Z");
    private static final Instant PRIMEIRO_DE_NOVEMBRO = Instant.parse("2026-11-01T03:00:00Z");
    private static final Instant PRIMEIRO_DE_JANEIRO = Instant.parse("2027-01-01T03:00:00Z");

    @Mock
    private TreinoRealizadoRepositoryPort treinoRepository;

    @Mock
    private ExercicioRepositoryPort exercicioRepository;

    private final Clock noiteDe30DeNovembro = Clock.fixed(Instant.parse("2026-12-01T01:00:00Z"), ZoneOffset.UTC);
    private final Clock dezembro = Clock.fixed(Instant.parse("2026-12-15T15:00:00Z"), ZoneOffset.UTC);

    private Exercicio supino;

    @BeforeEach
    void setUp() {
        supino = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Supino", "Barbell Bench Press", "Supino reto",
                GrupoMuscular.PEITO, Equipamento.BARRA, CategoriaExercicio.FORCA, "Supino/0.jpg", null, null,
                CRIACAO);
    }

    private void exerciciosExistentes(Exercicio... exercicios) {
        when(exercicioRepository.buscarPorIds(anyCollection())).thenAnswer(invocacao -> {
            Collection<UUID> ids = invocacao.getArgument(0);
            return List.of(exercicios).stream().filter(exercicio -> ids.contains(exercicio.getId())).toList();
        });
    }

    private SerieDoHistorico serie(String inicio, int repeticoes, String carga) {
        return new SerieDoHistorico(UUID.randomUUID(), Instant.parse(inicio), 3600, supino.getId(), repeticoes,
                new BigDecimal(carga));
    }

    @Nested
    class Resumo {

        private ResumoMensalDeTreinoService service(Clock clock) {
            return new ResumoMensalDeTreinoService(treinoRepository, exercicioRepository, clock);
        }

        @Test
        void consultaOMesPedidoOMesAnteriorEOHistoricoAntesDoMesNoFusoDeSaoPaulo() {
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, PRIMEIRO_DE_DEZEMBRO, PRIMEIRO_DE_JANEIRO, null))
                    .thenReturn(List.of(serie("2026-12-02T22:00:00Z", 8, "50")));
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, PRIMEIRO_DE_NOVEMBRO, PRIMEIRO_DE_DEZEMBRO, null))
                    .thenReturn(List.of(serie("2026-11-02T22:00:00Z", 8, "45")));
            when(treinoRepository.melhorForcaAntes(USUARIO_ID, PRIMEIRO_DE_DEZEMBRO))
                    .thenReturn(Map.of(supino.getId(), new BigDecimal("60.0")));
            exerciciosExistentes(supino);

            ResumoMensalDetalhe resumo = service(dezembro).executar(USUARIO_ID, YearMonth.of(2026, 12));

            assertThat(resumo.mes()).isEqualTo(YearMonth.of(2026, 12));
            assertThat(resumo.treinos()).isEqualTo(1);
            assertThat(resumo.comparacao().treinos()).isZero();
            assertThat(resumo.comparacao().volumeKg()).isEqualByComparingTo("40");
            ResumoMensalDetalhe.Exercicio item = resumo.exercicios().getFirst();
            assertThat(item.nome()).isEqualTo("Supino reto");
            assertThat(item.imagem()).isEqualTo("Supino/0.jpg");
            assertThat(item.grupoMuscular()).isEqualTo(GrupoMuscular.PEITO);
            assertThat(item.forcaEstimadaKg()).isEqualByComparingTo("63.3");
            assertThat(item.variacaoForcaKg()).isEqualByComparingTo("6.3");
            assertThat(item.recorde()).isTrue();
            assertThat(resumo.recordes()).singleElement().satisfies(recorde -> {
                assertThat(recorde.nome()).isEqualTo("Supino reto");
                assertThat(recorde.anteriorKg()).isEqualByComparingTo("60.0");
            });
            assertThat(resumo.porGrupo()).singleElement()
                    .satisfies(grupo -> assertThat(grupo.grupoMuscular()).isEqualTo(GrupoMuscular.PEITO));
        }

        @Test
        void semMesUsaOMesAtualDeSaoPauloMesmoQuandoEmUtcJaVirou() {
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, PRIMEIRO_DE_NOVEMBRO, PRIMEIRO_DE_DEZEMBRO, null))
                    .thenReturn(List.of());
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, Instant.parse("2026-10-01T03:00:00Z"),
                    PRIMEIRO_DE_NOVEMBRO, null)).thenReturn(List.of());
            when(treinoRepository.melhorForcaAntes(USUARIO_ID, PRIMEIRO_DE_NOVEMBRO)).thenReturn(Map.of());

            ResumoMensalDetalhe resumo = service(noiteDe30DeNovembro).executar(USUARIO_ID, null);

            assertThat(resumo.mes()).isEqualTo(YearMonth.of(2026, 11));
            assertThat(resumo.treinos()).isZero();
            verifyNoInteractions(exercicioRepository);
        }
    }

    @Nested
    class Evolucao {

        private EvolucaoDeExercicioService service() {
            return new EvolucaoDeExercicioService(treinoRepository, exercicioRepository, dezembro);
        }

        @Test
        void buscaOsUltimosMesesAteOMesAtual() {
            when(exercicioRepository.buscarPorId(supino.getId())).thenReturn(Optional.of(supino));
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, Instant.parse("2026-07-01T03:00:00Z"),
                    PRIMEIRO_DE_JANEIRO, supino.getId()))
                    .thenReturn(List.of(serie("2026-12-02T22:00:00Z", 8, "50")));

            EvolucaoDetalhe evolucao = service().executar(USUARIO_ID, supino.getId(), 6);

            assertThat(evolucao.nome()).isEqualTo("Supino reto");
            assertThat(evolucao.grupoMuscular()).isEqualTo(GrupoMuscular.PEITO);
            assertThat(evolucao.meses()).extracting(PontoDeEvolucao::mes)
                    .containsExactly(YearMonth.of(2026, 7), YearMonth.of(2026, 8), YearMonth.of(2026, 9),
                            YearMonth.of(2026, 10), YearMonth.of(2026, 11), YearMonth.of(2026, 12));
            assertThat(evolucao.meses().getLast().forcaEstimadaKg()).isEqualByComparingTo("63.3");
            verify(treinoRepository).seriesNoPeriodo(USUARIO_ID, Instant.parse("2026-07-01T03:00:00Z"),
                    PRIMEIRO_DE_JANEIRO, supino.getId());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, 25})
        void mesesForaDoIntervaloSaoRejeitados(int meses) {
            assertThatThrownBy(() -> service().executar(USUARIO_ID, supino.getId(), meses))
                    .isInstanceOf(TreinoInvalidoException.class)
                    .hasMessage("Meses deve ser entre 1 e 24");
            verifyNoInteractions(treinoRepository, exercicioRepository);
        }

        @Test
        void aceita24Meses() {
            when(exercicioRepository.buscarPorId(supino.getId())).thenReturn(Optional.of(supino));
            when(treinoRepository.seriesNoPeriodo(USUARIO_ID, Instant.parse("2025-01-01T03:00:00Z"),
                    PRIMEIRO_DE_JANEIRO, supino.getId())).thenReturn(List.of());

            assertThat(service().executar(USUARIO_ID, supino.getId(), 24).meses()).hasSize(24);
        }

        @Test
        void exercicioDeOutroUsuarioNaoEEncontrado() {
            Exercicio doOutro = Exercicio.reconstituirProprio(UUID.randomUUID(), UUID.randomUUID(), "Do outro",
                    GrupoMuscular.PEITO, null, true, CRIACAO);
            when(exercicioRepository.buscarPorId(doOutro.getId())).thenReturn(Optional.of(doOutro));

            assertThatThrownBy(() -> service().executar(USUARIO_ID, doOutro.getId(), 6))
                    .isInstanceOf(ExercicioNaoEncontradoException.class);
            verifyNoInteractions(treinoRepository);
        }
    }
}
