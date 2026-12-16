package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record FichaTreinoRequest(@NotBlank(message = "Letra é obrigatória") String letra,
                                 @NotBlank(message = "Título é obrigatório") String titulo,
                                 String descricao,
                                 @NotEmpty(message = "Selecione ao menos um exercício") List<UUID> exercicioIds) {
}
