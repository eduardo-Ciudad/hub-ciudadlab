package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroDoFeed;
import br.com.ciudadlab.hub.modules.feed.application.port.out.FinanceiroFonte;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.UUID;

@Component
public class FinanceiroFonteAdapter implements FinanceiroFonte {

    private final ConsultarSaldoUseCase consultarSaldo;
    private final ResumoMensalUseCase resumoMensal;

    public FinanceiroFonteAdapter(ConsultarSaldoUseCase consultarSaldo, ResumoMensalUseCase resumoMensal) {
        this.consultarSaldo = consultarSaldo;
        this.resumoMensal = resumoMensal;
    }

    @Override
    public FinanceiroDoFeed resumo(UUID usuarioId, YearMonth mes) {
        ResumoMensal resumo = resumoMensal.executar(usuarioId, mes);
        return new FinanceiroDoFeed(consultarSaldo.executar(usuarioId).saldo(), resumo.entradas(), resumo.saidas());
    }
}
