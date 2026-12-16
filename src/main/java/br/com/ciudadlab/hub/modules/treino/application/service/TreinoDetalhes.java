package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDoTreinoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRealizadoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieRealizada;
import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

final class TreinoDetalhes {

    private TreinoDetalhes() {
    }

    static TreinoRealizadoDetalhe montar(TreinoRealizado treino, SessaoDoTreino sessao,
                                         Map<UUID, Exercicio> exercicios) {
        List<ExercicioDoTreinoDetalhe> itens = treino.exercicioIds().stream()
                .map(id -> {
                    Exercicio exercicio = exercicios.get(id);
                    if (exercicio == null) {
                        return null;
                    }
                    List<SerieRealizada> series = treino.seriesDe(id);
                    BigDecimal volume = series.stream().map(SerieRealizada::volumeKg)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new ExercicioDoTreinoDetalhe(id, exercicio.nomeExibicao(), exercicio.getGrupoMuscular(),
                            primeiraImagem(exercicio), volume, series.stream().map(TreinoDetalhes::serie).toList());
                })
                .filter(Objects::nonNull)
                .toList();

        return new TreinoRealizadoDetalhe(treino.getSessaoId(), treino.getFichaId(), treino.getFichaLetra(),
                treino.getFichaTitulo(), sessao.titulo(), sessao.inicio(), sessao.fim(), sessao.duracaoSegundos(),
                sessao.observacao(), treino.volumeKg(), itens);
    }

    static String primeiraImagem(Exercicio exercicio) {
        return exercicio.imagens().stream().findFirst().orElse(null);
    }

    private static SerieDetalhe serie(SerieRealizada serie) {
        return new SerieDetalhe(serie.getNumero(), serie.getRepeticoes(), serie.getCargaKg());
    }
}
