package br.com.ciudadlab.hub.modules.financeiro.application.service;

import br.com.ciudadlab.hub.shared.time.Fuso;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

final class DataDeReferencia {

    private DataDeReferencia() {
    }

    static LocalDate hoje(Clock clock) {
        return LocalDate.now(clock.withZone(Fuso.SAO_PAULO));
    }

    static YearMonth mesOuAtual(YearMonth mes, Clock clock) {
        return mes != null ? mes : YearMonth.now(clock.withZone(Fuso.SAO_PAULO));
    }
}
