package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.ConclusaoInvalidaException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConclusaoCompromissoTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final LocalDate SEGUNDA = LocalDate.of(2026, 12, 7);

    private final Compromisso compromisso = Compromisso.novo(UUID.randomUUID(), "Corrida", Categoria.FITNESS,
            DiasDaSemana.de(MONDAY, FRIDAY), null, false, AGORA);

    @Test
    void deveRegistrarConclusaoDeHoje() {
        ConclusaoCompromisso conclusao = ConclusaoCompromisso.registrar(compromisso, SEXTA, SEXTA, AGORA);

        assertThat(conclusao.getCompromissoId()).isEqualTo(compromisso.getId());
        assertThat(conclusao.getData()).isEqualTo(SEXTA);
        assertThat(conclusao.getConcluidoEm()).isEqualTo(AGORA);
        assertThat(conclusao.isNew()).isTrue();
    }

    @Test
    void deveRegistrarConclusaoDeUmDiaPassado() {
        assertThat(ConclusaoCompromisso.registrar(compromisso, SEGUNDA, SEXTA, AGORA).getData()).isEqualTo(SEGUNDA);
    }

    @Test
    void deveRejeitarDiaFuturo() {
        assertThatThrownBy(() -> ConclusaoCompromisso.registrar(compromisso, SEXTA.plusDays(3), SEXTA, AGORA))
                .isInstanceOf(ConclusaoInvalidaException.class)
                .hasMessage("Não é possível concluir um dia que ainda não chegou");
    }

    @Test
    void deveRejeitarDiaEmQueOCompromissoNaoAcontece() {
        assertThatThrownBy(() -> ConclusaoCompromisso.registrar(compromisso, SEXTA.minusDays(1), SEXTA, AGORA))
                .isInstanceOf(ConclusaoInvalidaException.class)
                .hasMessage("Este compromisso não acontece neste dia da semana");
    }

    @Test
    void deveRejeitarDataNula() {
        assertThatThrownBy(() -> ConclusaoCompromisso.registrar(compromisso, null, SEXTA, AGORA))
                .isInstanceOf(ConclusaoInvalidaException.class);
    }
}
