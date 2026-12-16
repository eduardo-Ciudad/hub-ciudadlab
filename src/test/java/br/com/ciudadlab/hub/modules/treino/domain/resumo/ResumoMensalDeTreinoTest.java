package br.com.ciudadlab.hub.modules.treino.domain.resumo;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Recorde;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.ResumoDeExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.VolumePorGrupo;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ResumoMensalDeTreinoTest {

    private static final YearMonth DEZEMBRO = YearMonth.of(2026, 12);
    private static final UUID SUPINO = UUID.randomUUID();
    private static final UUID REMADA = UUID.randomUUID();
    private static final UUID FLEXAO = UUID.randomUUID();
    private static final Map<UUID, GrupoMuscular> GRUPOS = Map.of(SUPINO, GrupoMuscular.PEITO,
            REMADA, GrupoMuscular.DORSAIS, FLEXAO, GrupoMuscular.PEITO);

    private static final class Treino {

        private final UUID sessaoId = UUID.randomUUID();
        private final Instant inicio;
        private final int duracao;
        private final List<SerieDoHistorico> series = new ArrayList<>();

        private Treino(String inicio, int duracao) {
            this.inicio = Instant.parse(inicio);
            this.duracao = duracao;
        }

        Treino serie(UUID exercicioId, int repeticoes, String carga) {
            series.add(new SerieDoHistorico(sessaoId, inicio, duracao, exercicioId, repeticoes,
                    carga == null ? null : new BigDecimal(carga)));
            return this;
        }
    }

    private static Treino treino(String inicio, int duracao) {
        return new Treino(inicio, duracao);
    }

    private static List<SerieDoHistorico> series(Treino... treinos) {
        List<SerieDoHistorico> todas = new ArrayList<>();
        for (Treino treino : treinos) {
            todas.addAll(treino.series);
        }
        return todas;
    }

    private static ResumoMensal resumo(List<SerieDoHistorico> doMes, List<SerieDoHistorico> anterior,
                                       Map<UUID, BigDecimal> melhorAntes) {
        return ResumoMensalDeTreino.calcular(DEZEMBRO, doMes, anterior, melhorAntes, GRUPOS);
    }

    private static ResumoDeExercicio exercicio(ResumoMensal resumo, UUID id) {
        return resumo.exercicios().stream().filter(item -> item.exercicioId().equals(id)).findFirst().orElseThrow();
    }

    @Nested
    class Forca {

        @ParameterizedTest
        @CsvSource({"8, 50, 63.3", "1, 100, 103.3", "12, 40, 56.0", "10, 42.5, 56.7", "9, 14.5, 18.9"})
        void usaEpleyArredondandoParaUmaCasa(int repeticoes, String carga, String esperado) {
            assertThat(ForcaEstimada.de(repeticoes, new BigDecimal(carga))).hasValueSatisfying(valor ->
                    assertThat(valor).isEqualByComparingTo(esperado));
        }

        @Test
        void naoEstimaAcimaDe12RepeticoesSemCargaOuComCargaZero() {
            assertThat(ForcaEstimada.de(13, new BigDecimal("40"))).isEmpty();
            assertThat(ForcaEstimada.de(10, null)).isEmpty();
            assertThat(ForcaEstimada.de(10, BigDecimal.ZERO)).isEmpty();
        }
    }

    @Test
    void mesVazioZeraTudo() {
        ResumoMensal resumo = resumo(List.of(), List.of(), Map.of());

        assertThat(resumo.mes()).isEqualTo(DEZEMBRO);
        assertThat(resumo.treinos()).isZero();
        assertThat(resumo.duracaoTotalSegundos()).isZero();
        assertThat(resumo.series()).isZero();
        assertThat(resumo.volumeKg()).isEqualByComparingTo("0");
        assertThat(resumo.comparacao().treinos()).isZero();
        assertThat(resumo.comparacao().volumeKg()).isEqualByComparingTo("0");
        assertThat(resumo.diasComTreino()).isEmpty();
        assertThat(resumo.porGrupo()).isEmpty();
        assertThat(resumo.exercicios()).isEmpty();
        assertThat(resumo.recordes()).isEmpty();
    }

    @Test
    void totaisContamTreinosDistintosEDuracaoUmaVezPorSessao() {
        List<SerieDoHistorico> doMes = series(
                treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 10, "40").serie(SUPINO, 8, "45")
                        .serie(FLEXAO, 20, null),
                treino("2026-12-04T22:00:00Z", 1800).serie(REMADA, 12, "30"));

        ResumoMensal resumo = resumo(doMes, List.of(), Map.of());

        assertThat(resumo.treinos()).isEqualTo(2);
        assertThat(resumo.duracaoTotalSegundos()).isEqualTo(5400);
        assertThat(resumo.series()).isEqualTo(4);
        assertThat(resumo.volumeKg()).isEqualByComparingTo("1120");
    }

    @Test
    void diasComTreinoUsamOFusoDeSaoPauloSemRepetir() {
        List<SerieDoHistorico> doMes = series(
                treino("2026-12-03T02:30:00Z", 3600).serie(SUPINO, 10, "40"),
                treino("2026-12-02T15:00:00Z", 3600).serie(REMADA, 10, "30"),
                treino("2026-12-10T12:00:00Z", 3600).serie(SUPINO, 10, "40"));

        assertThat(resumo(doMes, List.of(), Map.of()).diasComTreino())
                .containsExactly(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 10));
    }

    @Test
    void comparacaoMostraADiferencaParaOMesAnterior() {
        List<SerieDoHistorico> doMes = series(
                treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 10, "40"),
                treino("2026-12-04T22:00:00Z", 3600).serie(SUPINO, 10, "40"));
        List<SerieDoHistorico> novembro = series(
                treino("2026-11-02T22:00:00Z", 3600).serie(SUPINO, 10, "50"));

        ResumoMensal resumo = resumo(doMes, novembro, Map.of());

        assertThat(resumo.comparacao().treinos()).isEqualTo(1);
        assertThat(resumo.comparacao().volumeKg()).isEqualByComparingTo("300");
    }

    @Test
    void porGrupoSomaSeriesEVolumeOrdenadoPeloMaiorVolume() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600)
                .serie(SUPINO, 10, "40").serie(FLEXAO, 20, null).serie(FLEXAO, 20, null)
                .serie(REMADA, 10, "60"));

        List<VolumePorGrupo> grupos = resumo(doMes, List.of(), Map.of()).porGrupo();

        assertThat(grupos).extracting(VolumePorGrupo::grupoMuscular)
                .containsExactly(GrupoMuscular.DORSAIS, GrupoMuscular.PEITO);
        assertThat(grupos.get(1).series()).isEqualTo(3);
        assertThat(grupos.get(1).volumeKg()).isEqualByComparingTo("400");
    }

    @Test
    void exercicioSemGrupoConhecidoNaoEntraNoPorGrupoMasEntraNosTotais() {
        UUID desconhecido = UUID.randomUUID();
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(desconhecido, 10, "10"));

        ResumoMensal resumo = resumo(doMes, List.of(), Map.of());

        assertThat(resumo.porGrupo()).isEmpty();
        assertThat(resumo.volumeKg()).isEqualByComparingTo("100");
    }

    @Test
    void exercicioMostraVezesCargaMaximaEMelhorForca() {
        List<SerieDoHistorico> doMes = series(
                treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 10, "40").serie(SUPINO, 8, "50"),
                treino("2026-12-04T22:00:00Z", 3600).serie(SUPINO, 20, "55"));

        ResumoDeExercicio supino = exercicio(resumo(doMes, List.of(), Map.of()), SUPINO);

        assertThat(supino.vezes()).isEqualTo(2);
        assertThat(supino.cargaMaximaKg()).isEqualByComparingTo("55");
        assertThat(supino.forcaEstimadaKg()).isEqualByComparingTo("63.3");
    }

    @Test
    void exercicioSoComPesoCorporalNaoTemCargaNemForca() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(FLEXAO, 20, null));

        ResumoDeExercicio flexao = exercicio(resumo(doMes, List.of(), Map.of()), FLEXAO);

        assertThat(flexao.vezes()).isEqualTo(1);
        assertThat(flexao.cargaMaximaKg()).isNull();
        assertThat(flexao.forcaEstimadaKg()).isNull();
        assertThat(flexao.variacaoForcaKg()).isNull();
        assertThat(flexao.recorde()).isFalse();
    }

    @Test
    void variacaoComparaComAMelhorForcaDoMesAnterior() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 8, "50"));
        List<SerieDoHistorico> novembro = series(treino("2026-11-02T22:00:00Z", 3600).serie(SUPINO, 8, "45"));

        assertThat(exercicio(resumo(doMes, novembro, Map.of()), SUPINO).variacaoForcaKg())
                .isEqualByComparingTo("6.3");
    }

    @Test
    void semMesAnteriorAVariacaoENula() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 8, "50"));

        assertThat(exercicio(resumo(doMes, List.of(), Map.of()), SUPINO).variacaoForcaKg()).isNull();
    }

    @Test
    void recordeQuandoSuperaTodoOHistoricoAnterior() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600)
                .serie(SUPINO, 8, "50").serie(REMADA, 10, "40"));
        Map<UUID, BigDecimal> melhorAntes = Map.of(SUPINO, new BigDecimal("60.0"), REMADA, new BigDecimal("60.0"));

        ResumoMensal resumo = resumo(doMes, List.of(), melhorAntes);

        assertThat(exercicio(resumo, SUPINO).recorde()).isTrue();
        assertThat(exercicio(resumo, REMADA).recorde()).isFalse();
        assertThat(resumo.recordes()).containsExactly(
                new Recorde(SUPINO, new BigDecimal("63.3"), new BigDecimal("60.0")));
    }

    @Test
    void empateComOMelhorAnteriorNaoERecorde() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 8, "50"));

        ResumoMensal resumo = resumo(doMes, List.of(), Map.of(SUPINO, new BigDecimal("63.3")));

        assertThat(exercicio(resumo, SUPINO).recorde()).isFalse();
        assertThat(resumo.recordes()).isEmpty();
    }

    @Test
    void primeiraVezNoExercicioNaoERecorde() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 8, "50"));

        assertThat(resumo(doMes, List.of(), Map.of()).recordes()).isEmpty();
    }

    @Test
    void recordesVemDoMaiorGanhoParaOMenor() {
        List<SerieDoHistorico> doMes = series(treino("2026-12-02T22:00:00Z", 3600)
                .serie(SUPINO, 1, "100").serie(REMADA, 1, "100"));
        Map<UUID, BigDecimal> melhorAntes = Map.of(SUPINO, new BigDecimal("100.0"), REMADA, new BigDecimal("90.0"));

        assertThat(resumo(doMes, List.of(), melhorAntes).recordes()).extracting(Recorde::exercicioId)
                .containsExactly(REMADA, SUPINO);
    }

    @Test
    void exerciciosVemDoMaisFeitoParaOMenosFeito() {
        List<SerieDoHistorico> doMes = series(
                treino("2026-12-02T22:00:00Z", 3600).serie(REMADA, 10, "40"),
                treino("2026-12-04T22:00:00Z", 3600).serie(SUPINO, 10, "40").serie(REMADA, 10, "40"),
                treino("2026-12-06T22:00:00Z", 3600).serie(REMADA, 10, "40"));

        assertThat(resumo(doMes, List.of(), Map.of()).exercicios()).extracting(ResumoDeExercicio::exercicioId)
                .containsExactly(REMADA, SUPINO);
    }

    @Nested
    class Evolucao {

        @Test
        void geraUmPontoPorMesEmOrdemComMesesVaziosZerados() {
            List<SerieDoHistorico> historico = series(
                    treino("2026-10-05T22:00:00Z", 3600).serie(SUPINO, 8, "45"),
                    treino("2026-12-02T22:00:00Z", 3600).serie(SUPINO, 8, "50").serie(SUPINO, 8, "50"),
                    treino("2026-12-09T22:00:00Z", 3600).serie(SUPINO, 10, "40"));

            List<PontoDeEvolucao> pontos = ResumoMensalDeTreino.evolucao(DEZEMBRO, 3, historico);

            assertThat(pontos).extracting(PontoDeEvolucao::mes)
                    .containsExactly(YearMonth.of(2026, 10), YearMonth.of(2026, 11), DEZEMBRO);
            assertThat(pontos.get(0).forcaEstimadaKg()).isEqualByComparingTo("57.0");
            PontoDeEvolucao novembro = pontos.get(1);
            assertThat(novembro.vezes()).isZero();
            assertThat(novembro.volumeKg()).isEqualByComparingTo("0");
            assertThat(novembro.cargaMaximaKg()).isNull();
            assertThat(novembro.forcaEstimadaKg()).isNull();
            PontoDeEvolucao dezembro = pontos.get(2);
            assertThat(dezembro.vezes()).isEqualTo(2);
            assertThat(dezembro.cargaMaximaKg()).isEqualByComparingTo("50");
            assertThat(dezembro.forcaEstimadaKg()).isEqualByComparingTo("63.3");
            assertThat(dezembro.volumeKg()).isEqualByComparingTo("1200");
        }

        @Test
        void treinoNaNoiteDoUltimoDiaContaNoMesDeSaoPaulo() {
            List<SerieDoHistorico> historico = series(
                    treino("2026-12-01T01:30:00Z", 3600).serie(SUPINO, 8, "50"));

            List<PontoDeEvolucao> pontos = ResumoMensalDeTreino.evolucao(DEZEMBRO, 2, historico);

            assertThat(pontos.get(0).mes()).isEqualTo(YearMonth.of(2026, 11));
            assertThat(pontos.get(0).vezes()).isEqualTo(1);
            assertThat(pontos.get(1).vezes()).isZero();
        }

        @Test
        void umMesSoDevolveUmPonto() {
            assertThat(ResumoMensalDeTreino.evolucao(DEZEMBRO, 1, List.of())).hasSize(1);
        }
    }
}
