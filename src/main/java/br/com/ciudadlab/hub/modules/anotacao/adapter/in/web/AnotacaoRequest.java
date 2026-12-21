package br.com.ciudadlab.hub.modules.anotacao.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record AnotacaoRequest(@NotBlank(message = "Texto é obrigatório") String texto, Instant lembrarEm) {
}
