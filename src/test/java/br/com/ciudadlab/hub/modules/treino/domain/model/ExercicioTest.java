package br.com.ciudadlab.hub.modules.treino.domain.model;

import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExercicioTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-15T15:00:00Z");

    private static Exercicio supinoDoCatalogo(String nomePt) {
        return Exercicio.reconstituirCatalogo(UUID.randomUUID(), "Barbell_Bench_Press_-_Medium_Grip",
                "Barbell Bench Press - Medium Grip", nomePt, GrupoMuscular.PEITO, Equipamento.BARRA,
                CategoriaExercicio.FORCA, "Barbell_Bench_Press_-_Medium_Grip/0.jpg",
                "Barbell_Bench_Press_-_Medium_Grip/1.jpg", "Lie back on a flat bench.\nLower the bar.", AGORA);
    }

    @Test
    void deveCriarExercicioProprioAtivoComNomeLimpoECategoriaForca() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "  Supino na Smith  ", GrupoMuscular.PEITO,
                Equipamento.MAQUINA, AGORA);

        assertThat(exercicio.getId()).isNotNull();
        assertThat(exercicio.isNew()).isTrue();
        assertThat(exercicio.getNome()).isEqualTo("Supino na Smith");
        assertThat(exercicio.getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(exercicio.getCodigoCatalogo()).isNull();
        assertThat(exercicio.isCatalogo()).isFalse();
        assertThat(exercicio.isAtivo()).isTrue();
        assertThat(exercicio.getCategoria()).isEqualTo(CategoriaExercicio.FORCA);
        assertThat(exercicio.imagens()).isEmpty();
        assertThat(exercicio.passosInstrucao()).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void naoDeveCriarSemNome(String nome) {
        assertThatThrownBy(() -> Exercicio.proprio(USUARIO_ID, nome, GrupoMuscular.PEITO, null, AGORA))
                .isInstanceOf(ExercicioInvalidoException.class)
                .hasMessage("Nome é obrigatório");
    }

    @Test
    void deveAceitarNomeCom100CaracteresDepoisDoStrip() {
        String nome = "a".repeat(100);

        assertThat(Exercicio.proprio(USUARIO_ID, "  " + nome + "  ", GrupoMuscular.PEITO, null, AGORA).getNome())
                .isEqualTo(nome);
    }

    @Test
    void naoDeveCriarComNomeMaiorQue100Caracteres() {
        assertThatThrownBy(() -> Exercicio.proprio(USUARIO_ID, "a".repeat(101), GrupoMuscular.PEITO, null, AGORA))
                .isInstanceOf(ExercicioInvalidoException.class)
                .hasMessage("Nome deve ter no máximo 100 caracteres");
    }

    @Test
    void naoDeveCriarSemGrupoMuscular() {
        assertThatThrownBy(() -> Exercicio.proprio(USUARIO_ID, "Supino", null, null, AGORA))
                .isInstanceOf(ExercicioInvalidoException.class)
                .hasMessage("Grupo muscular é obrigatório");
    }

    @Test
    void naoDeveExistirExercicioSemOrigemOuComAsDuasOrigens() {
        assertThatThrownBy(() -> Exercicio.reconstituirCatalogo(UUID.randomUUID(), null, "x", null,
                GrupoMuscular.PEITO, null, CategoriaExercicio.FORCA, null, null, null, AGORA))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Exercicio.reconstituirProprio(UUID.randomUUID(), null, "x", GrupoMuscular.PEITO,
                null, true, AGORA))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveEditarExercicioProprio() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "Supino", GrupoMuscular.PEITO, Equipamento.BARRA, AGORA);

        exercicio.editar(" Remada curvada ", GrupoMuscular.DORSAIS, null);

        assertThat(exercicio.getNome()).isEqualTo("Remada curvada");
        assertThat(exercicio.getGrupoMuscular()).isEqualTo(GrupoMuscular.DORSAIS);
        assertThat(exercicio.getEquipamento()).isNull();
    }

    @Test
    void edicaoInvalidaNaoAlteraNada() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "Supino", GrupoMuscular.PEITO, Equipamento.BARRA, AGORA);

        assertThatThrownBy(() -> exercicio.editar("Supino", null, Equipamento.HALTER))
                .isInstanceOf(ExercicioInvalidoException.class);

        assertThat(exercicio.getGrupoMuscular()).isEqualTo(GrupoMuscular.PEITO);
        assertThat(exercicio.getEquipamento()).isEqualTo(Equipamento.BARRA);
    }

    @Test
    void naoDeveEditarNemDesativarExercicioDoCatalogo() {
        Exercicio supino = supinoDoCatalogo(null);

        assertThatThrownBy(() -> supino.editar("Outro", GrupoMuscular.PEITO, null))
                .isInstanceOf(ExercicioNaoEditavelException.class);
        assertThatThrownBy(supino::desativar).isInstanceOf(ExercicioNaoEditavelException.class);

        assertThat(supino.getNome()).isEqualTo("Barbell Bench Press - Medium Grip");
        assertThat(supino.isAtivo()).isTrue();
    }

    @Test
    void deveDesativarExercicioProprio() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "Supino", GrupoMuscular.PEITO, null, AGORA);

        exercicio.desativar();

        assertThat(exercicio.isAtivo()).isFalse();
    }

    @Test
    void catalogoEVisivelParaQualquerUsuario() {
        assertThat(supinoDoCatalogo(null).visivelPara(UUID.randomUUID())).isTrue();
    }

    @Test
    void exercicioProprioSoEVisivelParaODonoEnquantoAtivo() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "Supino", GrupoMuscular.PEITO, null, AGORA);

        assertThat(exercicio.visivelPara(USUARIO_ID)).isTrue();
        assertThat(exercicio.visivelPara(UUID.randomUUID())).isFalse();

        exercicio.desativar();

        assertThat(exercicio.visivelPara(USUARIO_ID)).isFalse();
    }

    @Test
    void nomeExibicaoPrefereTraducao() {
        assertThat(supinoDoCatalogo("Supino reto com barra").nomeExibicao()).isEqualTo("Supino reto com barra");
        assertThat(supinoDoCatalogo(null).nomeExibicao()).isEqualTo("Barbell Bench Press - Medium Grip");
        assertThat(supinoDoCatalogo("  ").nomeExibicao()).isEqualTo("Barbell Bench Press - Medium Grip");
    }

    @Test
    void imagensVemNaOrdemInicioEFim() {
        assertThat(supinoDoCatalogo(null).imagens()).containsExactly(
                "Barbell_Bench_Press_-_Medium_Grip/0.jpg", "Barbell_Bench_Press_-_Medium_Grip/1.jpg");
    }

    @Test
    void instrucoesViramPassosSemLinhasVazias() {
        Exercicio exercicio = Exercicio.reconstituirCatalogo(UUID.randomUUID(), "x", "X", null, GrupoMuscular.PEITO,
                null, CategoriaExercicio.FORCA, null, null, " Passo 1 \r\n\n  Passo 2\n", AGORA);

        assertThat(exercicio.passosInstrucao()).containsExactly("Passo 1", "Passo 2");
    }

    @Test
    void temNomeIgnoraMaiusculas() {
        Exercicio exercicio = Exercicio.proprio(USUARIO_ID, "Supino", GrupoMuscular.PEITO, null, AGORA);

        assertThat(exercicio.temNome("SUPINO")).isTrue();
        assertThat(exercicio.temNome("Remada")).isFalse();
    }
}
