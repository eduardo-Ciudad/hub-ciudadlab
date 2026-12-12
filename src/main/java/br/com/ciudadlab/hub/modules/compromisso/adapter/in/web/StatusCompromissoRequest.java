package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import jakarta.validation.constraints.NotNull;

public record StatusCompromissoRequest(@NotNull(message = "Informe se o compromisso está ativo") Boolean ativo) {
}
