package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record EditarCompromissoComando(UUID usuarioId, UUID compromissoId, String titulo, Categoria categoria,
                                       Set<DayOfWeek> dias, LocalTime horario, boolean notificar) {
}
