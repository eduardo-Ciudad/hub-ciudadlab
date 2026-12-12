package br.com.ciudadlab.hub.modules.compromisso.domain.model;

import br.com.ciudadlab.hub.modules.compromisso.domain.exception.DiasDaSemanaInvalidoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.NotificacaoSemHorarioException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.TituloInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompromissoTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final LocalTime SEIS_E_MEIA = LocalTime.of(6, 30);

    private Compromisso corrida() {
        return Compromisso.novo(USUARIO_ID, "Corrida", Categoria.FITNESS, DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY),
                SEIS_E_MEIA, true, AGORA);
    }

    @Test
    void deveCriarCompromissoAtivo() {
        Compromisso compromisso = Compromisso.novo(USUARIO_ID, "  Corrida  ", Categoria.FITNESS,
                DiasDaSemana.de(MONDAY), SEIS_E_MEIA, true, AGORA);

        assertThat(compromisso.getId()).isNotNull();
        assertThat(compromisso.getTitulo()).isEqualTo("Corrida");
        assertThat(compromisso.getCategoria()).isEqualTo(Categoria.FITNESS);
        assertThat(compromisso.getHorario()).isEqualTo(SEIS_E_MEIA);
        assertThat(compromisso.isNotificar()).isTrue();
        assertThat(compromisso.isAtivo()).isTrue();
        assertThat(compromisso.isNew()).isTrue();
    }

    @Test
    void deveAceitarCompromissoSemHorarioQuandoNaoNotifica() {
        Compromisso compromisso = Compromisso.novo(USUARIO_ID, "Ler", Categoria.ESTUDO, DiasDaSemana.todos(),
                null, false, AGORA);

        assertThat(compromisso.getHorario()).isNull();
    }

    @Test
    void deveRejeitarNotificacaoSemHorario() {
        assertThatThrownBy(() -> Compromisso.novo(USUARIO_ID, "Ler", Categoria.ESTUDO, DiasDaSemana.todos(),
                null, true, AGORA))
                .isInstanceOf(NotificacaoSemHorarioException.class)
                .hasMessage("Para receber notificação, informe o horário");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarTituloVazio(String titulo) {
        assertThatThrownBy(() -> Compromisso.novo(USUARIO_ID, titulo, Categoria.OUTRO, DiasDaSemana.todos(),
                null, false, AGORA))
                .isInstanceOf(TituloInvalidoException.class);
    }

    @Test
    void deveRejeitarTituloComMaisDeCemCaracteres() {
        assertThatThrownBy(() -> Compromisso.novo(USUARIO_ID, "a".repeat(101), Categoria.OUTRO, DiasDaSemana.todos(),
                null, false, AGORA))
                .isInstanceOf(TituloInvalidoException.class);
    }

    @Test
    void deveRejeitarDiasNulos() {
        assertThatThrownBy(() -> Compromisso.novo(USUARIO_ID, "Ler", Categoria.ESTUDO, null, null, false, AGORA))
                .isInstanceOf(DiasDaSemanaInvalidoException.class);
    }

    @Test
    void deveOcorrerSomenteNosDiasEscolhidos() {
        Compromisso compromisso = corrida();

        assertThat(compromisso.ocorreEm(LocalDate.of(2026, 12, 7))).isTrue();
        assertThat(compromisso.ocorreEm(LocalDate.of(2026, 12, 9))).isTrue();
        assertThat(compromisso.ocorreEm(LocalDate.of(2026, 12, 11))).isTrue();
        assertThat(compromisso.ocorreEm(LocalDate.of(2026, 12, 8))).isFalse();
        assertThat(compromisso.ocorreEm(LocalDate.of(2026, 12, 13))).isFalse();
    }

    @Test
    void deveEditarTodosOsCampos() {
        Compromisso compromisso = corrida();

        compromisso.editar("Academia", Categoria.FITNESS, DiasDaSemana.de(MONDAY), LocalTime.of(18, 0), false);

        assertThat(compromisso.getTitulo()).isEqualTo("Academia");
        assertThat(compromisso.getDiasDaSemana()).isEqualTo(DiasDaSemana.de(MONDAY));
        assertThat(compromisso.getHorario()).isEqualTo(LocalTime.of(18, 0));
        assertThat(compromisso.isNotificar()).isFalse();
    }

    @Test
    void edicaoInvalidaNaoDeveAlterarNada() {
        Compromisso compromisso = corrida();

        assertThatThrownBy(() -> compromisso.editar("Academia", Categoria.FITNESS, DiasDaSemana.de(MONDAY), null, true))
                .isInstanceOf(NotificacaoSemHorarioException.class);

        assertThat(compromisso.getTitulo()).isEqualTo("Corrida");
        assertThat(compromisso.getHorario()).isEqualTo(SEIS_E_MEIA);
        assertThat(compromisso.getDiasDaSemana()).isEqualTo(DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY));
    }

    @Test
    void deveDesativarEAtivar() {
        Compromisso compromisso = corrida();

        compromisso.desativar();
        assertThat(compromisso.isAtivo()).isFalse();

        compromisso.ativar();
        assertThat(compromisso.isAtivo()).isTrue();
    }

    @Test
    void devePertencerSomenteAoUsuarioQueCriou() {
        assertThat(corrida().pertenceA(USUARIO_ID)).isTrue();
        assertThat(corrida().pertenceA(UUID.randomUUID())).isFalse();
    }

    @Test
    void reconstituidoNaoDeveSerConsideradoNovo() {
        Compromisso compromisso = Compromisso.reconstituir(UUID.randomUUID(), USUARIO_ID, "Corrida", Categoria.FITNESS,
                DiasDaSemana.todos(), null, false, false, AGORA);

        assertThat(compromisso.isNew()).isFalse();
        assertThat(compromisso.isAtivo()).isFalse();
    }
}
