package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TotaisFinanceiros;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumoMensalServiceTest {

    private static final Instant VIRADA_DO_ANO_EM_UTC = Instant.parse("2027-01-01T02:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private ResumoMensalService service;

    @BeforeEach
    void setUp() {
        service = new ResumoMensalService(transacaoRepository, Clock.fixed(VIRADA_DO_ANO_EM_UTC, ZoneOffset.UTC));
    }

    @Test
    void deveResumirOMesInformado() {
        when(transacaoRepository.somarPorPeriodo(USUARIO_ID, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)))
                .thenReturn(new TotaisFinanceiros(new BigDecimal("2000.00"), new BigDecimal("1234.56"), 7));

        ResumoMensal resumo = service.executar(USUARIO_ID, YearMonth.of(2026, 2));

        assertThat(resumo.mes()).isEqualTo(YearMonth.of(2026, 2));
        assertThat(resumo.entradas()).isEqualByComparingTo("2000.00");
        assertThat(resumo.saidas()).isEqualByComparingTo("1234.56");
        assertThat(resumo.saldo()).isEqualByComparingTo("765.44");
        assertThat(resumo.quantidade()).isEqualTo(7);
    }

    @Test
    void semMesInformadoDeveUsarOMesAtualDeSaoPaulo() {
        when(transacaoRepository.somarPorPeriodo(USUARIO_ID, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(TotaisFinanceiros.ZERADO);

        ResumoMensal resumo = service.executar(USUARIO_ID, null);

        assertThat(resumo.mes()).isEqualTo(YearMonth.of(2026, 12));
    }

    @Test
    void mesSemTransacoesDeveRetornarZerosENaoNulos() {
        when(transacaoRepository.somarPorPeriodo(USUARIO_ID, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)))
                .thenReturn(TotaisFinanceiros.ZERADO);

        ResumoMensal resumo = service.executar(USUARIO_ID, YearMonth.of(2026, 3));

        assertThat(resumo.entradas()).isNotNull().isEqualByComparingTo("0");
        assertThat(resumo.saidas()).isNotNull().isEqualByComparingTo("0");
        assertThat(resumo.saldo()).isNotNull().isEqualByComparingTo("0");
        assertThat(resumo.quantidade()).isZero();
    }
}
