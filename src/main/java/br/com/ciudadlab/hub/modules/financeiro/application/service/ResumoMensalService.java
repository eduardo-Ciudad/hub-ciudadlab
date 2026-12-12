package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TotaisFinanceiros;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.UUID;

@Transactional(readOnly = true)
public class ResumoMensalService implements ResumoMensalUseCase {

    private final TransacaoRepositoryPort transacaoRepository;
    private final Clock clock;

    public ResumoMensalService(TransacaoRepositoryPort transacaoRepository, Clock clock) {
        this.transacaoRepository = transacaoRepository;
        this.clock = clock;
    }

    @Override
    public ResumoMensal executar(UUID usuarioId, YearMonth mes) {
        YearMonth referencia = DataDeReferencia.mesOuAtual(mes, clock);
        TotaisFinanceiros totais = transacaoRepository.somarPorPeriodo(usuarioId, referencia.atDay(1),
                referencia.atEndOfMonth());

        return new ResumoMensal(referencia, totais.entradas(), totais.saidas(), totais.saldo(), totais.quantidade());
    }
}
