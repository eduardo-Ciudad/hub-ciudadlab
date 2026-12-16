package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFicha;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UltimoTreinoResponse(UUID fichaId, List<Exercicio> exercicios) {

    public record Exercicio(UUID id, String nome, GrupoMuscular grupoMuscular, String imagem, Instant ultimaVez,
                            List<SerieDetalhe> series) {

        static Exercicio de(UltimoExercicioDetalhe exercicio, UrlsDeImagem urls) {
            return new Exercicio(exercicio.exercicioId(), exercicio.nome(), exercicio.grupoMuscular(),
                    urls.completar(exercicio.imagem()), exercicio.ultimaVez(), exercicio.series());
        }
    }

    static UltimoTreinoResponse de(UltimoTreinoDaFicha ultimo, UrlsDeImagem urls) {
        return new UltimoTreinoResponse(ultimo.fichaId(),
                ultimo.exercicios().stream().map(exercicio -> Exercicio.de(exercicio, urls)).toList());
    }
}
