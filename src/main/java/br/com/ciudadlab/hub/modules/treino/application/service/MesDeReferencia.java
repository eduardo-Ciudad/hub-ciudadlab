package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.shared.time.Fuso;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;

record MesDeReferencia(YearMonth mes, Instant de, Instant ate) {

    static MesDeReferencia de(YearMonth mes, Clock clock) {
        YearMonth referencia = mes != null ? mes : atual(clock);
        return new MesDeReferencia(referencia, inicio(referencia), inicio(referencia.plusMonths(1)));
    }

    static YearMonth atual(Clock clock) {
        return YearMonth.now(clock.withZone(Fuso.SAO_PAULO));
    }

    static Instant inicio(YearMonth mes) {
        return mes.atDay(1).atStartOfDay(Fuso.SAO_PAULO).toInstant();
    }

    MesDeReferencia anterior() {
        YearMonth anterior = mes.minusMonths(1);
        return new MesDeReferencia(anterior, inicio(anterior), de);
    }
}
