package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.DataInvalidaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarTransacaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-12T01:30:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private RegistrarTransacaoService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarTransacaoService(transacaoRepository, Clock.fixed(AGORA, ZoneOffset.UTC));
    }

    @Test
    void deveRegistrarTransacaoDoUsuario() {
        when(transacaoRepository.salvar(any(Transacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        TransacaoDetalhe detalhe = service.executar(new RegistrarTransacaoComando(USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("42.90"), "Mercado", LocalDate.of(2026, 12, 10)));

        ArgumentCaptor<Transacao> captor = ArgumentCaptor.forClass(Transacao.class);
        verify(transacaoRepository).salvar(captor.capture());
        Transacao salva = captor.getValue();

        assertThat(salva.getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(salva.getCriadoEm()).isEqualTo(AGORA);
        assertThat(detalhe.id()).isEqualTo(salva.getId());
        assertThat(detalhe.tipo()).isEqualTo(TipoTransacao.SAIDA);
        assertThat(detalhe.valor()).isEqualTo(new BigDecimal("42.90"));
        assertThat(detalhe.descricao()).isEqualTo("Mercado");
        assertThat(detalhe.data()).isEqualTo(LocalDate.of(2026, 12, 10));
    }

    @Test
    void deveUsarODiaDeSaoPauloParaAceitarAData() {
        when(transacaoRepository.salvar(any(Transacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        TransacaoDetalhe detalhe = service.executar(new RegistrarTransacaoComando(USUARIO_ID, TipoTransacao.SAIDA,
                BigDecimal.TEN, "Jantar", LocalDate.of(2026, 12, 11)));

        assertThat(detalhe.data()).isEqualTo(LocalDate.of(2026, 12, 11));
    }

    @Test
    void deveRejeitarDataQueAindaNaoChegouEmSaoPaulo() {
        assertThatThrownBy(() -> service.executar(new RegistrarTransacaoComando(USUARIO_ID, TipoTransacao.SAIDA,
                BigDecimal.TEN, "Jantar", LocalDate.of(2026, 12, 12))))
                .isInstanceOf(DataInvalidaException.class);

        verifyNoInteractions(transacaoRepository);
    }
}
