package br.com.ciudadlab.hub.modules.refeicao.domain.model;

import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefeicaoTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 11);

    @Test
    void deveCriarRefeicaoAtiva() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "  Almoço  ", LocalTime.of(12, 0), AGORA);

        assertThat(refeicao.getId()).isNotNull();
        assertThat(refeicao.getNome()).isEqualTo("Almoço");
        assertThat(refeicao.getHorario()).isEqualTo(LocalTime.of(12, 0));
        assertThat(refeicao.isAtiva()).isTrue();
        assertThat(refeicao.isNew()).isTrue();
    }

    @Test
    void horarioEOpcional() {
        assertThat(Refeicao.nova(USUARIO_ID, "Lanche", null, AGORA).getHorario()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarNomeVazio(String nome) {
        assertThatThrownBy(() -> Refeicao.nova(USUARIO_ID, nome, null, AGORA))
                .isInstanceOf(RefeicaoInvalidaException.class)
                .hasMessage("Nome é obrigatório");
    }

    @Test
    void deveAceitarNomeComCinquentaCaracteresERejeitarMais() {
        assertThat(Refeicao.nova(USUARIO_ID, "a".repeat(50), null, AGORA).getNome()).hasSize(50);
        assertThatThrownBy(() -> Refeicao.nova(USUARIO_ID, "a".repeat(51), null, AGORA))
                .isInstanceOf(RefeicaoInvalidaException.class);
    }

    @Test
    void deveEditarNomeEHorario() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Almoço", LocalTime.of(12, 0), AGORA);

        refeicao.editar(" Almoço tardio ", LocalTime.of(14, 0));

        assertThat(refeicao.getNome()).isEqualTo("Almoço tardio");
        assertThat(refeicao.getHorario()).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void edicaoInvalidaNaoDeveAlterarNada() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Almoço", LocalTime.of(12, 0), AGORA);

        assertThatThrownBy(() -> refeicao.editar("", LocalTime.of(14, 0))).isInstanceOf(RefeicaoInvalidaException.class);

        assertThat(refeicao.getNome()).isEqualTo("Almoço");
        assertThat(refeicao.getHorario()).isEqualTo(LocalTime.of(12, 0));
    }

    @Test
    void deveDesativarEAtivar() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Ceia", null, AGORA);

        refeicao.desativar();
        assertThat(refeicao.isAtiva()).isFalse();

        refeicao.ativar();
        assertThat(refeicao.isAtiva()).isTrue();
    }

    @Test
    void temNomeDeveIgnorarMaiusculas() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Almoço", null, AGORA);

        assertThat(refeicao.temNome("ALMOÇO")).isTrue();
        assertThat(refeicao.temNome("Jantar")).isFalse();
    }

    @Test
    void devePertencerSomenteAoUsuarioQueCriou() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Café", null, AGORA);

        assertThat(refeicao.pertenceA(USUARIO_ID)).isTrue();
        assertThat(refeicao.pertenceA(UUID.randomUUID())).isFalse();
    }

    @Test
    void registroDeveAceitarHojeEDiasPassados() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Café", null, AGORA);

        RegistroRefeicao registro = RegistroRefeicao.registrar(refeicao, HOJE, HOJE, AGORA);

        assertThat(registro.getRefeicaoId()).isEqualTo(refeicao.getId());
        assertThat(registro.getData()).isEqualTo(HOJE);
        assertThat(registro.getRegistradoEm()).isEqualTo(AGORA);
        assertThat(RegistroRefeicao.registrar(refeicao, HOJE.minusDays(5), HOJE, AGORA).getData()).isEqualTo(HOJE.minusDays(5));
    }

    @Test
    void registroDeveRejeitarDiaFuturoEDataNula() {
        Refeicao refeicao = Refeicao.nova(USUARIO_ID, "Café", null, AGORA);

        assertThatThrownBy(() -> RegistroRefeicao.registrar(refeicao, HOJE.plusDays(1), HOJE, AGORA))
                .isInstanceOf(RefeicaoInvalidaException.class)
                .hasMessage("Não é possível marcar uma refeição de um dia que ainda não chegou");
        assertThatThrownBy(() -> RegistroRefeicao.registrar(refeicao, null, HOJE, AGORA))
                .isInstanceOf(RefeicaoInvalidaException.class);
    }
}
