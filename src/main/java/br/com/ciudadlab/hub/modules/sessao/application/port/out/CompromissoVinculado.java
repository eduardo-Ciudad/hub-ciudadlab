package br.com.ciudadlab.hub.modules.sessao.application.port.out;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;

import java.time.DayOfWeek;
import java.util.Set;
import java.util.UUID;

public record CompromissoVinculado(UUID id, Modulo modulo, Set<DayOfWeek> dias) {
}
