package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensal;

import java.math.BigDecimal;

public record ResumoMensalResponse(String mes, BigDecimal entradas, BigDecimal saidas, BigDecimal saldo, long quantidade) {

    static ResumoMensalResponse de(ResumoMensal resumo) {
        return new ResumoMensalResponse(resumo.mes().toString(), resumo.entradas(), resumo.saidas(), resumo.saldo(),
                resumo.quantidade());
    }
}
