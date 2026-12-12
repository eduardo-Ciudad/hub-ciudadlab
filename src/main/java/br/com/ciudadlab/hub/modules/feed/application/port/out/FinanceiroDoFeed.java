package br.com.ciudadlab.hub.modules.feed.application.port.out;

import java.math.BigDecimal;

public record FinanceiroDoFeed(BigDecimal saldo, BigDecimal entradasDoMes, BigDecimal saidasDoMes) {
}
