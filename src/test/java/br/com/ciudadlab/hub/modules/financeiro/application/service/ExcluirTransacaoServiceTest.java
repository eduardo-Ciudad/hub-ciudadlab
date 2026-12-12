package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExcluirTransacaoServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private ExcluirTransacaoService service;
    private Transacao transacao;

    @BeforeEach
    void setUp() {
        service = new ExcluirTransacaoService(transacaoRepository);
        transacao = Transacao.reconstituir(UUID.randomUUID(), USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("50.00"), "Mercado", LocalDate.of(2026, 12, 5), Instant.parse("2026-12-05T12:00:00Z"));
    }

    @Test
    void deveExcluirTransacaoDoProprioUsuario() {
        when(transacaoRepository.buscarPorId(transacao.getId())).thenReturn(Optional.of(transacao));

        service.executar(USUARIO_ID, transacao.getId());

        verify(transacaoRepository).excluir(transacao);
    }

    @Test
    void naoDeveExcluirTransacaoDeOutroUsuario() {
        when(transacaoRepository.buscarPorId(transacao.getId())).thenReturn(Optional.of(transacao));

        assertThatThrownBy(() -> service.executar(UUID.randomUUID(), transacao.getId()))
                .isInstanceOf(TransacaoNaoEncontradaException.class);

        verify(transacaoRepository, never()).excluir(any());
    }

    @Test
    void deveRetornarNaoEncontradaParaIdInexistente() {
        UUID id = UUID.randomUUID();
        when(transacaoRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(USUARIO_ID, id))
                .isInstanceOf(TransacaoNaoEncontradaException.class);
    }
}
