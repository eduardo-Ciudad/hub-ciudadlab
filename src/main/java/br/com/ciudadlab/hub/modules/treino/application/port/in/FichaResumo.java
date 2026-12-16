package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.List;
import java.util.UUID;

public record FichaResumo(UUID id, String letra, String titulo, String descricao, int quantidadeExercicios,
                          List<GrupoMuscular> gruposMusculares) {
}
