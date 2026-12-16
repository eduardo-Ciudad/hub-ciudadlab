package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ExercicioRequest(@NotBlank(message = "Nome é obrigatório") String nome,
                               @NotNull(message = "Grupo muscular é obrigatório") GrupoMuscular grupoMuscular,
                               Equipamento equipamento) {
}
