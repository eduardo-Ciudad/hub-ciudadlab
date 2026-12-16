package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDoTreinoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TreinoRealizadoResponse(UUID sessaoId, UUID fichaId, String fichaLetra, String fichaTitulo,
                                      String titulo, Instant inicio, Instant fim, int duracaoSegundos,
                                      String observacao, BigDecimal volumeKg, List<Exercicio> exercicios) {

    public record Exercicio(UUID id, String nome, GrupoMuscular grupoMuscular, String imagem, BigDecimal volumeKg,
                            List<SerieDetalhe> series) {

        static Exercicio de(ExercicioDoTreinoDetalhe exercicio, UrlsDeImagem urls) {
            return new Exercicio(exercicio.exercicioId(), exercicio.nome(), exercicio.grupoMuscular(),
                    urls.completar(exercicio.imagem()), exercicio.volumeKg(), exercicio.series());
        }
    }

    static TreinoRealizadoResponse de(TreinoRealizadoDetalhe treino, UrlsDeImagem urls) {
        return new TreinoRealizadoResponse(treino.sessaoId(), treino.fichaId(), treino.fichaLetra(),
                treino.fichaTitulo(), treino.titulo(), treino.inicio(), treino.fim(), treino.duracaoSegundos(),
                treino.observacao(), treino.volumeKg(),
                treino.exercicios().stream().map(exercicio -> Exercicio.de(exercicio, urls)).toList());
    }
}
