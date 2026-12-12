package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TotaisFinanceiros;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarSaldoServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private ConsultarSaldoService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarSaldoService(transacaoRepository);
    }

    @Test
    void saldoDeveSerEntradasMenosSaidas() {
        when(transacaoRepository.somarTudo(USUARIO_ID))
                .thenReturn(new TotaisFinanceiros(new BigDecimal("1250.50"), new BigDecimal("300.25"), 3));

        assertThat(service.executar(USUARIO_ID).saldo()).isEqualByComparingTo("950.25");
    }

    @Test
    void saldoPodeFicarNegativo() {
        when(transacaoRepository.somarTudo(USUARIO_ID))
                .thenReturn(new TotaisFinanceiros(new BigDecimal("100.00"), new BigDecimal("150.00"), 2));

        assertThat(service.executar(USUARIO_ID).saldo()).isEqualByComparingTo("-50.00");
    }

    @Test
    void semTransacoesSaldoDeveSerZero() {
        when(transacaoRepository.somarTudo(USUARIO_ID)).thenReturn(TotaisFinanceiros.ZERADO);

        assertThat(service.executar(USUARIO_ID).saldo()).isNotNull().isEqualByComparingTo("0");
    }
}
