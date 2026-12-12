package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;

final class CompromissoTestData {

    static final Instant CRIADO_EM = Instant.parse("2026-12-01T12:00:00Z");

    private CompromissoTestData() {
    }

    static Compromisso corrida(UUID usuarioId) {
        return Compromisso.reconstituir(UUID.randomUUID(), usuarioId, "Corrida", Categoria.FITNESS,
                DiasDaSemana.de(MONDAY, WEDNESDAY, FRIDAY), LocalTime.of(6, 30), true, true, CRIADO_EM);
    }

    static Compromisso compromisso(UUID usuarioId, String titulo, DiasDaSemana dias, LocalTime horario) {
        return Compromisso.reconstituir(UUID.randomUUID(), usuarioId, titulo, Categoria.OUTRO, dias, horario, false,
                true, CRIADO_EM);
    }
}
