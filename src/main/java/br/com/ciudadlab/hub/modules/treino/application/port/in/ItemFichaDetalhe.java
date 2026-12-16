package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.UUID;

public record ItemFichaDetalhe(UUID exercicioId, String nome, GrupoMuscular grupoMuscular, Equipamento equipamento,
                               String imagem, boolean ativo) {
}
