package br.com.ciudadlab.hub.modules.feed.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProgressoTest {

    @Test
    void deveSomarDoisProgressos() {
        assertThat(Progresso.somar(new Progresso(2, 3), new Progresso(1, 2))).isEqualTo(new Progresso(3, 5));
    }

    @Test
    void diaVazioDeveSerZeroDeZero() {
        assertThat(Progresso.somar(new Progresso(0, 0), new Progresso(0, 0))).isEqualTo(new Progresso(0, 0));
    }

    @Test
    void naoDeveAceitarMaisConcluidosQueOTotalNemNegativos() {
        assertThatThrownBy(() -> new Progresso(3, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Progresso(-1, 2)).isInstanceOf(IllegalArgumentException.class);
    }
}
