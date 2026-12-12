package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.shared.time.Fuso;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;

record PeriodoDoMes(YearMonth mes, Instant de, Instant ate) {

    static PeriodoDoMes de(YearMonth mes, Clock clock) {
        YearMonth referencia = mes != null ? mes : YearMonth.now(clock.withZone(Fuso.SAO_PAULO));
        Instant de = referencia.atDay(1).atStartOfDay(Fuso.SAO_PAULO).toInstant();
        Instant ate = referencia.plusMonths(1).atDay(1).atStartOfDay(Fuso.SAO_PAULO).toInstant();
        return new PeriodoDoMes(referencia, de, ate);
    }
}
