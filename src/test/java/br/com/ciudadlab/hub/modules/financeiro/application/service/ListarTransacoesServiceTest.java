package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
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
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarTransacoesServiceTest {

    private static final Instant VIRADA_DO_ANO_EM_UTC = Instant.parse("2027-01-01T02:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private ListarTransacoesService service;

    @BeforeEach
    void setUp() {
        service = new ListarTransacoesService(transacaoRepository, Clock.fixed(VIRADA_DO_ANO_EM_UTC, ZoneOffset.UTC));
    }

    @Test
    void deveListarDoPrimeiroAoUltimoDiaDoMesInformado() {
        Transacao transacao = Transacao.reconstituir(UUID.randomUUID(), USUARIO_ID, TipoTransacao.SAIDA,
                new BigDecimal("30.00"), "Uber", LocalDate.of(2026, 11, 20), VIRADA_DO_ANO_EM_UTC);
        when(transacaoRepository.listarPorPeriodo(USUARIO_ID, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(transacao));

        List<TransacaoDetalhe> resultado = service.executar(USUARIO_ID, YearMonth.of(2026, 11));

        assertThat(resultado).extracting(TransacaoDetalhe::descricao).containsExactly("Uber");
    }

    @Test
    void semMesInformadoDeveUsarOMesAtualDeSaoPaulo() {
        when(transacaoRepository.listarPorPeriodo(USUARIO_ID, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of());

        assertThat(service.executar(USUARIO_ID, null)).isEmpty();
    }
}
