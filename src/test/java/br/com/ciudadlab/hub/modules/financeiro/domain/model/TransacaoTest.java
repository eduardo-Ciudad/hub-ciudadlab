package br.com.ciudadlab.hub.modules.financeiro.domain.model;

import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DataInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DescricaoInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransacaoTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 11);
    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");

    private Transacao novaValida() {
        return Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, new BigDecimal("50.00"), "Mercado", HOJE, HOJE, AGORA);
    }

    @Test
    void deveCriarTransacaoValida() {
        Transacao transacao = Transacao.nova(USUARIO_ID, TipoTransacao.ENTRADA, new BigDecimal("1500"), "  Salário  ",
                HOJE.minusDays(3), HOJE, AGORA);

        assertThat(transacao.getId()).isNotNull();
        assertThat(transacao.getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(transacao.getTipo()).isEqualTo(TipoTransacao.ENTRADA);
        assertThat(transacao.getValor()).isEqualByComparingTo("1500").hasScaleOf(2);
        assertThat(transacao.getDescricao()).isEqualTo("Salário");
        assertThat(transacao.getData()).isEqualTo(HOJE.minusDays(3));
        assertThat(transacao.getCriadoEm()).isEqualTo(AGORA);
        assertThat(transacao.isNew()).isTrue();
    }

    @Test
    void deveAceitarDataDeHoje() {
        assertThat(novaValida().getData()).isEqualTo(HOJE);
    }

    @Test
    void deveRejeitarDataFutura() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, BigDecimal.TEN, "Mercado",
                HOJE.plusDays(1), HOJE, AGORA))
                .isInstanceOf(DataInvalidaException.class)
                .hasMessage("Data não pode ser futura");
    }

    @Test
    void deveRejeitarDataNula() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, BigDecimal.TEN, "Mercado",
                null, HOJE, AGORA))
                .isInstanceOf(DataInvalidaException.class)
                .hasMessage("Data é obrigatória");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1", "-0.01"})
    void deveRejeitarValorZeroOuNegativo(String valor) {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, new BigDecimal(valor), "Mercado",
                HOJE, HOJE, AGORA))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("Valor deve ser maior que zero");
    }

    @Test
    void deveRejeitarValorNulo() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, null, "Mercado", HOJE, HOJE, AGORA))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveRejeitarValorComMaisDeDuasCasasDecimais() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, new BigDecimal("10.005"), "Mercado",
                HOJE, HOJE, AGORA))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("Valor deve ter no máximo 2 casas decimais");
    }

    @Test
    void deveAceitarZerosAMaisNasCasasDecimais() {
        Transacao transacao = Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, new BigDecimal("10.500"), "Mercado",
                HOJE, HOJE, AGORA);

        assertThat(transacao.getValor()).isEqualTo(new BigDecimal("10.50"));
    }

    @Test
    void deveRejeitarValorAcimaDoMaximo() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, new BigDecimal("10000000000.00"),
                "Mercado", HOJE, HOJE, AGORA))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarDescricaoVazia(String descricao) {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, BigDecimal.TEN, descricao,
                HOJE, HOJE, AGORA))
                .isInstanceOf(DescricaoInvalidaException.class)
                .hasMessage("Descrição é obrigatória");
    }

    @Test
    void deveAceitarDescricaoComCentoEVinteCaracteres() {
        Transacao transacao = Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, BigDecimal.TEN, "a".repeat(120),
                HOJE, HOJE, AGORA);

        assertThat(transacao.getDescricao()).hasSize(120);
    }

    @Test
    void deveRejeitarDescricaoComMaisDeCentoEVinteCaracteres() {
        assertThatThrownBy(() -> Transacao.nova(USUARIO_ID, TipoTransacao.SAIDA, BigDecimal.TEN, "a".repeat(121),
                HOJE, HOJE, AGORA))
                .isInstanceOf(DescricaoInvalidaException.class);
    }

    @Test
    void deveEditarTodosOsCampos() {
        Transacao transacao = novaValida();

        transacao.editar(TipoTransacao.ENTRADA, new BigDecimal("80"), "Reembolso", HOJE.minusDays(1), HOJE);

        assertThat(transacao.getTipo()).isEqualTo(TipoTransacao.ENTRADA);
        assertThat(transacao.getValor()).isEqualTo(new BigDecimal("80.00"));
        assertThat(transacao.getDescricao()).isEqualTo("Reembolso");
        assertThat(transacao.getData()).isEqualTo(HOJE.minusDays(1));
    }

    @Test
    void edicaoInvalidaNaoDeveAlterarNada() {
        Transacao transacao = novaValida();

        assertThatThrownBy(() -> transacao.editar(TipoTransacao.ENTRADA, new BigDecimal("80"), "Reembolso",
                HOJE.plusDays(1), HOJE))
                .isInstanceOf(DataInvalidaException.class);

        assertThat(transacao.getTipo()).isEqualTo(TipoTransacao.SAIDA);
        assertThat(transacao.getValor()).isEqualTo(new BigDecimal("50.00"));
        assertThat(transacao.getDescricao()).isEqualTo("Mercado");
        assertThat(transacao.getData()).isEqualTo(HOJE);
    }

    @Test
    void devePertencerSomenteAoUsuarioQueCriou() {
        Transacao transacao = novaValida();

        assertThat(transacao.pertenceA(USUARIO_ID)).isTrue();
        assertThat(transacao.pertenceA(UUID.randomUUID())).isFalse();
    }

    @Test
    void reconstituidaNaoDeveSerConsideradaNova() {
        Transacao transacao = Transacao.reconstituir(UUID.randomUUID(), USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("50.00"), "Mercado", HOJE, AGORA);

        assertThat(transacao.isNew()).isFalse();
    }
}
