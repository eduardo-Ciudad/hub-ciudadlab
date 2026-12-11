package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import java.math.BigDecimal;
import java.time.YearMonth;

public record ResumoMensal(YearMonth mes, BigDecimal entradas, BigDecimal saidas, BigDecimal saldo, long quantidade) {
}
