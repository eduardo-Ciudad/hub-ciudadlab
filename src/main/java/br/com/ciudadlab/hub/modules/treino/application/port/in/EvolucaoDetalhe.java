package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.PontoDeEvolucao;

import java.util.List;
import java.util.UUID;

public record EvolucaoDetalhe(UUID exercicioId, String nome, GrupoMuscular grupoMuscular,
                              List<PontoDeEvolucao> meses) {
}
