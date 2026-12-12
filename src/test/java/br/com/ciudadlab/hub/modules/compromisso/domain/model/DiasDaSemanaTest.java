package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.DiasDaSemanaInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiasDaSemanaTest {

    @Test
    void cadaDiaDeveTerOProprioBit() {
        assertThat(DiasDaSemana.de(MONDAY).bits()).isEqualTo(1);
        assertThat(DiasDaSemana.de(DayOfWeek.TUESDAY).bits()).isEqualTo(2);
        assertThat(DiasDaSemana.de(WEDNESDAY).bits()).isEqualTo(4);
        assertThat(DiasDaSemana.de(DayOfWeek.THURSDAY).bits()).isEqualTo(8);
        assertThat(DiasDaSemana.de(FRIDAY).bits()).isEqualTo(16);
        assertThat(DiasDaSemana.de(SATURDAY).bits()).isEqualTo(32);
        assertThat(DiasDaSemana.de(SUNDAY).bits()).isEqualTo(64);
    }

    @Test
    void combinacoesDevemSomarOsBits() {
        assertThat(DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY).bits()).isEqualTo(21);
        assertThat(DiasDaSemana.de(SATURDAY, SUNDAY).bits()).isEqualTo(96);
        assertThat(DiasDaSemana.todos().bits()).isEqualTo(127);
    }

    @Test
    void todasAsCombinacoesDevemIrEVoltarDosBits() {
        IntStream.rangeClosed(1, 127).forEach(bits ->
                assertThat(DiasDaSemana.deBits(bits).bits()).isEqualTo(bits));
    }

    @Test
    void deBitsDeveMontarOsDiasCorretos() {
        assertThat(DiasDaSemana.deBits(21).dias()).containsExactlyInAnyOrder(MONDAY, WEDNESDAY, FRIDAY);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 128, 255})
    void deveRejeitarBitsForaDoIntervalo(int bits) {
        assertThatThrownBy(() -> DiasDaSemana.deBits(bits)).isInstanceOf(DiasDaSemanaInvalidoException.class);
    }

    @Test
    void deveRejeitarConjuntoVazioOuNulo() {
        assertThatThrownBy(() -> new DiasDaSemana(Set.of()))
                .isInstanceOf(DiasDaSemanaInvalidoException.class)
                .hasMessage("Escolha pelo menos um dia da semana");
        assertThatThrownBy(() -> new DiasDaSemana(null))
                .isInstanceOf(DiasDaSemanaInvalidoException.class);
    }

    @Test
    void deveRejeitarDiaNulo() {
        Set<DayOfWeek> comNulo = new HashSet<>(Arrays.asList(MONDAY, null));

        assertThatThrownBy(() -> new DiasDaSemana(comNulo)).isInstanceOf(DiasDaSemanaInvalidoException.class);
    }

    @Test
    void deveInformarSeContemODia() {
        DiasDaSemana dias = DiasDaSemana.de(MONDAY, FRIDAY);

        assertThat(dias.contem(MONDAY)).isTrue();
        assertThat(dias.contem(SUNDAY)).isFalse();
    }

    @Test
    void emOrdemDeveRetornarDeSegundaADomingo() {
        assertThat(DiasDaSemana.de(SUNDAY, MONDAY, WEDNESDAY).emOrdem()).containsExactly(MONDAY, WEDNESDAY, SUNDAY);
    }

    @Test
    void naoDeveSerAfetadoPorMudancasNoConjuntoOriginal() {
        Set<DayOfWeek> original = new HashSet<>(Set.of(MONDAY));
        DiasDaSemana dias = new DiasDaSemana(original);

        original.add(SUNDAY);

        assertThat(dias.contem(SUNDAY)).isFalse();
    }
}
