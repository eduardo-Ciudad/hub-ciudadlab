package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.util.List;
import java.util.UUID;

public record ExercicioResponse(UUID id, String nome, String nomeOriginal, GrupoMuscular grupoMuscular,
                                Equipamento equipamento, CategoriaExercicio categoria, List<String> imagens,
                                List<String> instrucoes, boolean proprio) {

    static ExercicioResponse de(ExercicioDetalhe detalhe, UrlsDeImagem urls) {
        return new ExercicioResponse(detalhe.id(), detalhe.nome(), detalhe.nomeOriginal(), detalhe.grupoMuscular(),
                detalhe.equipamento(), detalhe.categoria(), urls.completar(detalhe.imagens()), detalhe.instrucoes(),
                detalhe.proprio());
    }
}
