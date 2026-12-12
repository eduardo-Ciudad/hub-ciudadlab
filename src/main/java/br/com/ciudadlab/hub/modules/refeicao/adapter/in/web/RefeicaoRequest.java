package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalTime;

public record RefeicaoRequest(@NotBlank(message = "Nome é obrigatório") String nome, LocalTime horario) {
}
