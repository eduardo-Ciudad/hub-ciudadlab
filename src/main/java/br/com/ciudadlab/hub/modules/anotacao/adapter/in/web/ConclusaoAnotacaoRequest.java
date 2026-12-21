package br.com.ciudadlab.hub.modules.anotacao.adapter.in.web;

import jakarta.validation.constraints.NotNull;

public record ConclusaoAnotacaoRequest(@NotNull(message = "Informe se a anotação está concluída") Boolean concluida) {
}
