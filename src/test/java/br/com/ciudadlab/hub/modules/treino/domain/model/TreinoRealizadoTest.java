package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TreinoRealizadoTest {

    private static final UUID SESSAO_ID = UUID.randomUUID();
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final UUID SUPINO = UUID.randomUUID();
    private static final UUID FLEXAO = UUID.randomUUID();
    private static final FichaDoTreino FICHA_A = new FichaDoTreino(UUID.randomUUID(), "A", "Peito e tríceps");

    private static SerieExecutada serie(int repeticoes, String carga) {
        return new SerieExecutada(repeticoes, carga == null ? null : new BigDecimal(carga));
    }

    private static ExercicioExecutado exercicio(UUID id, SerieExecutada... series) {
        return new ExercicioExecutado(id, List.of(series));
    }

    private static TreinoRealizado registrar(List<ExercicioExecutado> exercicios) {
        return TreinoRealizado.registrar(SESSAO_ID, USUARIO_ID, FICHA_A, exercicios, AGORA);
    }

    @Test
    void deveRegistrarSeriesNumeradasNaOrdemDosExercicios() {
        TreinoRealizado treino = registrar(List.of(
                exercicio(SUPINO, serie(12, "40"), serie(10, "45"), serie(8, "50.5")),
                exercicio(FLEXAO, serie(20, null))));

        assertThat(treino.getSessaoId()).isEqualTo(SESSAO_ID);
        assertThat(treino.getId()).isEqualTo(SESSAO_ID);
        assertThat(treino.isNew()).isTrue();
        assertThat(treino.getFichaId()).isEqualTo(FICHA_A.id());
        assertThat(treino.getFichaLetra()).isEqualTo("A");
        assertThat(treino.getFichaTitulo()).isEqualTo("Peito e tríceps");
        assertThat(treino.exercicioIds()).containsExactly(SUPINO, FLEXAO);

        List<SerieRealizada> supino = treino.seriesDe(SUPINO);
        assertThat(supino).extracting(SerieRealizada::getNumero).containsExactly((short) 1, (short) 2, (short) 3);
        assertThat(supino).extracting(SerieRealizada::getOrdemExercicio).containsOnly((short) 0);
        assertThat(supino).extracting(SerieRealizada::getRepeticoes)
                .containsExactly((short) 12, (short) 10, (short) 8);
        assertThat(supino.get(2).getCargaKg()).isEqualByComparingTo("50.50");
        assertThat(treino.seriesDe(FLEXAO).getFirst().getOrdemExercicio()).isEqualTo((short) 1);
        assertThat(treino.seriesDe(FLEXAO).getFirst().getCargaKg()).isNull();
    }

    @Test
    void treinoLivreNaoTemFicha() {
        TreinoRealizado treino = TreinoRealizado.registrar(SESSAO_ID, USUARIO_ID, null,
                List.of(exercicio(SUPINO, serie(10, "40"))), AGORA);

        assertThat(treino.getFichaId()).isNull();
        assertThat(treino.getFichaLetra()).isNull();
        assertThat(treino.getFichaTitulo()).isNull();
    }

    @Test
    void volumeSomaCargaVezesRepeticoesIgnorandoSemCarga() {
        TreinoRealizado treino = registrar(List.of(
                exercicio(SUPINO, serie(10, "40"), serie(8, "42.5")),
                exercicio(FLEXAO, serie(20, null))));

        assertThat(treino.volumeKg()).isEqualByComparingTo("740");
        assertThat(treino.seriesDe(SUPINO).get(1).volumeKg()).isEqualByComparingTo("340");
        assertThat(treino.seriesDe(FLEXAO).getFirst().volumeKg()).isEqualByComparingTo("0");
    }

    @Test
    void deveExigirAoMenosUmExercicio() {
        assertThatThrownBy(() -> registrar(List.of()))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Registre ao menos um exercício");
        assertThatThrownBy(() -> registrar(null))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Registre ao menos um exercício");
    }

    @Test
    void aceita30ExerciciosERejeita31() {
        List<ExercicioExecutado> trinta = IntStream.range(0, 30)
                .mapToObj(i -> exercicio(UUID.randomUUID(), serie(10, "10"))).toList();
        List<ExercicioExecutado> trintaEUm = IntStream.range(0, 31)
                .mapToObj(i -> exercicio(UUID.randomUUID(), serie(10, "10"))).toList();

        assertThat(registrar(trinta).exercicioIds()).hasSize(30);
        assertThatThrownBy(() -> registrar(trintaEUm))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("O treino pode ter no máximo 30 exercícios");
    }

    @Test
    void naoAceitaExercicioRepetido() {
        assertThatThrownBy(() -> registrar(List.of(exercicio(SUPINO, serie(10, "40")),
                exercicio(SUPINO, serie(8, "45")))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("O mesmo exercício não pode aparecer duas vezes no treino");
    }

    @Test
    void naoAceitaExercicioSemId() {
        assertThatThrownBy(() -> registrar(List.of(exercicio(null, serie(10, "40")))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Exercício inválido no treino");
    }

    @Test
    void cadaExercicioPrecisaDeSerie() {
        assertThatThrownBy(() -> registrar(List.of(new ExercicioExecutado(SUPINO, List.of()))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Cada exercício precisa de ao menos uma série");
    }

    @Test
    void aceita20SeriesERejeita21() {
        assertThat(registrar(List.of(new ExercicioExecutado(SUPINO, Collections.nCopies(20, serie(10, "40")))))
                .seriesDe(SUPINO)).hasSize(20);
        assertThatThrownBy(() -> registrar(List.of(new ExercicioExecutado(SUPINO,
                Collections.nCopies(21, serie(10, "40"))))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Um exercício pode ter no máximo 20 séries");
    }

    @Test
    void naoAceitaSerieNula() {
        List<SerieExecutada> comNula = new ArrayList<>(Arrays.asList(serie(10, "40"), null));

        assertThatThrownBy(() -> registrar(List.of(new ExercicioExecutado(SUPINO, comNula))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Série inválida no treino");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 101})
    void repeticoesForaDoIntervaloSaoRejeitadas(int repeticoes) {
        assertThatThrownBy(() -> registrar(List.of(exercicio(SUPINO, serie(repeticoes, "40")))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Repetições devem ser entre 1 e 100");
    }

    @Test
    void repeticoesSaoObrigatorias() {
        assertThatThrownBy(() -> registrar(List.of(exercicio(SUPINO, new SerieExecutada(null, BigDecimal.TEN)))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Repetições devem ser entre 1 e 100");
    }

    @Test
    void aceitaLimitesDeRepeticoesECarga() {
        TreinoRealizado treino = registrar(List.of(exercicio(SUPINO, serie(1, "0"), serie(100, "1000"))));

        assertThat(treino.seriesDe(SUPINO)).hasSize(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.5", "1000.01"})
    void cargaForaDoIntervaloERejeitada(String carga) {
        assertThatThrownBy(() -> registrar(List.of(exercicio(SUPINO, serie(10, carga)))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Carga deve ser entre 0 e 1000 kg");
    }

    @Test
    void cargaComMaisDeDuasCasasERejeitada() {
        assertThatThrownBy(() -> registrar(List.of(exercicio(SUPINO, serie(10, "40.125")))))
                .isInstanceOf(TreinoInvalidoException.class)
                .hasMessage("Carga pode ter no máximo 2 casas decimais");
    }

    @Test
    void zerosAMaisNaCargaSaoAceitos() {
        assertThat(registrar(List.of(exercicio(SUPINO, serie(10, "40.500")))).seriesDe(SUPINO).getFirst()
                .getCargaKg()).isEqualByComparingTo("40.5");
    }

    @Test
    void pertenceAoDono() {
        TreinoRealizado treino = registrar(List.of(exercicio(SUPINO, serie(10, "40"))));

        assertThat(treino.pertenceA(USUARIO_ID)).isTrue();
        assertThat(treino.pertenceA(UUID.randomUUID())).isFalse();
    }

    @Test
    void tituloDaSessaoUsaLetraETituloDaFicha() {
        assertThat(FICHA_A.tituloDaSessao()).isEqualTo("Treino A · Peito e tríceps");
    }
}
