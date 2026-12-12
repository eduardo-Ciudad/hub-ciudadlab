package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import jakarta.validation.constraints.NotNull;

public record StatusRefeicaoRequest(@NotNull(message = "Informe se a refeição está ativa") Boolean ativa) {
}
