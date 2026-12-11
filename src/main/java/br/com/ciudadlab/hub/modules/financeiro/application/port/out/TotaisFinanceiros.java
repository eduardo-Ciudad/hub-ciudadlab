package br.com.ciudadlab.hub.modules.financeiro.application.port.out;

import java.math.BigDecimal;

public record TotaisFinanceiros(BigDecimal entradas, BigDecimal saidas, long quantidade) {

    public static final TotaisFinanceiros ZERADO = new TotaisFinanceiros(BigDecimal.ZERO, BigDecimal.ZERO, 0);

    public BigDecimal saldo() {
        return entradas.subtract(saidas);
    }
}
