package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FichaTreinoTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");
    private static final Instant DEPOIS = Instant.parse("2026-12-16T15:00:00Z");
    private static final UUID SUPINO = UUID.randomUUID();
    private static final UUID CRUCIFIXO = UUID.randomUUID();
    private static final UUID TRICEPS = UUID.randomUUID();

    private static FichaTreino fichaA() {
        return FichaTreino.nova(USUARIO_ID, "A", "Peito e tríceps", null, List.of(SUPINO, CRUCIFIXO), AGORA);
    }

    private static List<UUID> ids(int quantidade) {
        return IntStream.range(0, quantidade).mapToObj(i -> UUID.randomUUID()).toList();
    }

    @Test
    void deveCriarFichaAtivaComExerciciosNaOrdem() {
        FichaTreino ficha = FichaTreino.nova(USUARIO_ID, " a ", "  Peito e tríceps ", "  Foco em carga  ",
                List.of(TRICEPS, SUPINO, CRUCIFIXO), AGORA);

        assertThat(ficha.getId()).isNotNull();
        assertThat(ficha.isNew()).isTrue();
        assertThat(ficha.getLetra()).isEqualTo("A");
        assertThat(ficha.getTitulo()).isEqualTo("Peito e tríceps");
        assertThat(ficha.getDescricao()).isEqualTo("Foco em carga");
        assertThat(ficha.isAtiva()).isTrue();
        assertThat(ficha.exercicioIds()).containsExactly(TRICEPS, SUPINO, CRUCIFIXO);
        assertThat(ficha.getCriadoEm()).isEqualTo(AGORA);
        assertThat(ficha.getAtualizadoEm()).isEqualTo(AGORA);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "AB", "1", "Ç", "-", "á"})
    void deveRejeitarLetraInvalida(String letra) {
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, letra, "Peito", null, List.of(SUPINO), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Letra deve ser uma única letra de A a Z");
    }

    @Test
    void aceitaQualquerLetraDeAAZ() {
        assertThat(FichaTreino.normalizarLetra("z")).isEqualTo("Z");
        assertThat(FichaTreino.normalizarLetra("A")).isEqualTo("A");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveExigirTitulo(String titulo) {
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", titulo, null, List.of(SUPINO), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Título é obrigatório");
    }

    @Test
    void tituloAceita60CaracteresERejeita61() {
        assertThat(FichaTreino.nova(USUARIO_ID, "A", "t".repeat(60), null, List.of(SUPINO), AGORA).getTitulo())
                .hasSize(60);
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "t".repeat(61), null, List.of(SUPINO), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Título deve ter no máximo 60 caracteres");
    }

    @Test
    void descricaoEmBrancoViraNula() {
        assertThat(FichaTreino.nova(USUARIO_ID, "A", "Peito", "   ", List.of(SUPINO), AGORA).getDescricao()).isNull();
    }

    @Test
    void descricaoAceita280CaracteresERejeita281() {
        assertThat(FichaTreino.nova(USUARIO_ID, "A", "Peito", "d".repeat(280), List.of(SUPINO), AGORA)
                .getDescricao()).hasSize(280);
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", "d".repeat(281), List.of(SUPINO), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Descrição deve ter no máximo 280 caracteres");
    }

    @Test
    void deveExigirAoMenosUmExercicio() {
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", null, List.of(), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Selecione ao menos um exercício");
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", null, null, AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Selecione ao menos um exercício");
    }

    @Test
    void aceita30ExerciciosERejeita31() {
        assertThat(FichaTreino.nova(USUARIO_ID, "A", "Peito", null, ids(30), AGORA).exercicioIds()).hasSize(30);
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", null, ids(31), AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("A ficha pode ter no máximo 30 exercícios");
    }

    @Test
    void naoAceitaExercicioRepetido() {
        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", null, List.of(SUPINO, CRUCIFIXO, SUPINO),
                AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("O mesmo exercício não pode aparecer duas vezes na ficha");
    }

    @Test
    void naoAceitaExercicioNulo() {
        List<UUID> comNulo = new ArrayList<>(Arrays.asList(SUPINO, null));

        assertThatThrownBy(() -> FichaTreino.nova(USUARIO_ID, "A", "Peito", null, comNulo, AGORA))
                .isInstanceOf(FichaTreinoInvalidaException.class)
                .hasMessage("Exercício inválido na ficha");
    }

    @Test
    void editarSubstituiTudoMantendoANovaOrdem() {
        FichaTreino ficha = fichaA();

        ficha.editar("b", "Costas", "Puxadas", List.of(TRICEPS, SUPINO), DEPOIS);

        assertThat(ficha.getLetra()).isEqualTo("B");
        assertThat(ficha.getTitulo()).isEqualTo("Costas");
        assertThat(ficha.getDescricao()).isEqualTo("Puxadas");
        assertThat(ficha.exercicioIds()).containsExactly(TRICEPS, SUPINO);
        assertThat(ficha.getAtualizadoEm()).isEqualTo(DEPOIS);
        assertThat(ficha.getCriadoEm()).isEqualTo(AGORA);
    }

    @Test
    void edicaoInvalidaNaoAlteraNada() {
        FichaTreino ficha = fichaA();

        assertThatThrownBy(() -> ficha.editar("B", "Costas", null, List.of(SUPINO, SUPINO), DEPOIS))
                .isInstanceOf(FichaTreinoInvalidaException.class);

        assertThat(ficha.getLetra()).isEqualTo("A");
        assertThat(ficha.getTitulo()).isEqualTo("Peito e tríceps");
        assertThat(ficha.exercicioIds()).containsExactly(SUPINO, CRUCIFIXO);
        assertThat(ficha.getAtualizadoEm()).isEqualTo(AGORA);
    }

    @Test
    void desativarMarcaInativaEAtualizaData() {
        FichaTreino ficha = fichaA();

        ficha.desativar(DEPOIS);

        assertThat(ficha.isAtiva()).isFalse();
        assertThat(ficha.getAtualizadoEm()).isEqualTo(DEPOIS);
    }

    @Test
    void pertenceAoDonoETemLetra() {
        FichaTreino ficha = fichaA();

        assertThat(ficha.pertenceA(USUARIO_ID)).isTrue();
        assertThat(ficha.pertenceA(UUID.randomUUID())).isFalse();
        assertThat(ficha.temLetra("A")).isTrue();
        assertThat(ficha.temLetra("B")).isFalse();
    }
}
