package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaResumo;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.List;
import java.util.UUID;

public record FichaResumoResponse(UUID id, String letra, String titulo, String descricao, int quantidadeExercicios,
                                  List<GrupoMuscular> gruposMusculares) {

    static FichaResumoResponse de(FichaResumo resumo) {
        return new FichaResumoResponse(resumo.id(), resumo.letra(), resumo.titulo(), resumo.descricao(),
                resumo.quantidadeExercicios(), resumo.gruposMusculares());
    }
}
