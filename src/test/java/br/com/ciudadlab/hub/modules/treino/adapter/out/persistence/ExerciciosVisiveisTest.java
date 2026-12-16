package br.com.ciudadlab.hub.modules.treino.adapter.out.persistence;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExerciciosVisiveisTest {

    @Test
    void deveEscaparCuringasDoLike() {
        assertThat(ExerciciosVisiveis.escaparLike("100%_ok\\")).isEqualTo("100\\%\\_ok\\\\");
    }

    @Test
    void textoComumNaoMuda() {
        assertThat(ExerciciosVisiveis.escaparLike("supino reto")).isEqualTo("supino reto");
    }
}
