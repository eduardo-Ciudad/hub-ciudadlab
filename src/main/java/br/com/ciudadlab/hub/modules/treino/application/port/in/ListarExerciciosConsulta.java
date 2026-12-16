package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.UUID;

public record ListarExerciciosConsulta(UUID usuarioId, String busca, GrupoMuscular grupoMuscular,
                                       Equipamento equipamento, int pagina, int tamanho) {
}
