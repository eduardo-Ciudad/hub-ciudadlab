package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record EvolucaoResponse(UUID id, String nome, GrupoMuscular grupoMuscular, List<Mes> meses) {

    public record Mes(String mes, int vezes, BigDecimal cargaMaximaKg, BigDecimal forcaEstimadaKg,
                      BigDecimal volumeKg) {
    }

    static EvolucaoResponse de(EvolucaoDetalhe evolucao) {
        return new EvolucaoResponse(evolucao.exercicioId(), evolucao.nome(), evolucao.grupoMuscular(),
                evolucao.meses().stream()
                        .map(ponto -> new Mes(ponto.mes().toString(), ponto.vezes(), ponto.cargaMaximaKg(),
                                ponto.forcaEstimadaKg(), ponto.volumeKg()))
                        .toList());
    }
}
