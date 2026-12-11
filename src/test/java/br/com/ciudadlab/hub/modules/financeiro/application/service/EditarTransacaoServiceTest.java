package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.ValorInvalidoException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditarTransacaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final LocalDate DATA = LocalDate.of(2026, 12, 5);

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private EditarTransacaoService service;
    private Transacao transacao;

    @BeforeEach
    void setUp() {
        service = new EditarTransacaoService(transacaoRepository, Clock.fixed(AGORA, ZoneOffset.UTC));
        transacao = Transacao.reconstituir(UUID.randomUUID(), USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("50.00"), "Mercado", DATA, AGORA);
    }

    @Test
    void deveEditarTransacaoDoProprioUsuario() {
        when(transacaoRepository.buscarPorId(transacao.getId())).thenReturn(Optional.of(transacao));
        when(transacaoRepository.salvar(transacao)).thenReturn(transacao);

        TransacaoDetalhe detalhe = service.executar(new EditarTransacaoComando(USUARIO_ID, transacao.getId(),
                TipoTransacao.ENTRADA, new BigDecimal("75"), "Reembolso", DATA.plusDays(1)));

        assertThat(detalhe.tipo()).isEqualTo(TipoTransacao.ENTRADA);
        assertThat(detalhe.valor()).isEqualTo(new BigDecimal("75.00"));
        assertThat(detalhe.descricao()).isEqualTo("Reembolso");
        assertThat(detalhe.data()).isEqualTo(DATA.plusDays(1));
    }

    @Test
    void deveRetornarNaoEncontradaParaTransacaoDeOutroUsuario() {
        when(transacaoRepository.buscarPorId(transacao.getId())).thenReturn(Optional.of(transacao));

        assertThatThrownBy(() -> service.executar(new EditarTransacaoComando(UUID.randomUUID(), transacao.getId(),
                TipoTransacao.ENTRADA, BigDecimal.TEN, "Invasão", DATA)))
                .isInstanceOf(TransacaoNaoEncontradaException.class);

        verify(transacaoRepository, never()).salvar(any());
        assertThat(transacao.getDescricao()).isEqualTo("Mercado");
    }

    @Test
    void deveRetornarNaoEncontradaParaIdInexistente() {
        UUID id = UUID.randomUUID();
        when(transacaoRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(new EditarTransacaoComando(USUARIO_ID, id,
                TipoTransacao.ENTRADA, BigDecimal.TEN, "Teste", DATA)))
                .isInstanceOf(TransacaoNaoEncontradaException.class);
    }

    @Test
    void naoDeveSalvarQuandoEdicaoForInvalida() {
        when(transacaoRepository.buscarPorId(transacao.getId())).thenReturn(Optional.of(transacao));

        assertThatThrownBy(() -> service.executar(new EditarTransacaoComando(USUARIO_ID, transacao.getId(),
                TipoTransacao.SAIDA, BigDecimal.ZERO, "Mercado", DATA)))
                .isInstanceOf(ValorInvalidoException.class);

        verify(transacaoRepository, never()).salvar(any());
    }
}
