package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.SerieDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFicha;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.UltimaExecucao;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Transactional(readOnly = true)
public class UltimoTreinoDaFichaService implements UltimoTreinoDaFichaUseCase {

    private final FichaTreinoRepositoryPort fichaRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final TreinoRealizadoRepositoryPort treinoRepository;

    public UltimoTreinoDaFichaService(FichaTreinoRepositoryPort fichaRepository,
                                      ExercicioRepositoryPort exercicioRepository,
                                      TreinoRealizadoRepositoryPort treinoRepository) {
        this.fichaRepository = fichaRepository;
        this.exercicioRepository = exercicioRepository;
        this.treinoRepository = treinoRepository;
    }

    @Override
    public UltimoTreinoDaFicha executar(UUID usuarioId, UUID fichaId) {
        FichaTreino ficha = FichaDoUsuario.buscar(fichaRepository, usuarioId, fichaId);
        List<UUID> ids = ficha.exercicioIds();
        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, ids);
        Map<UUID, UltimaExecucao> ultimas = treinoRepository.ultimasExecucoes(usuarioId, ids).stream()
                .collect(Collectors.toMap(UltimaExecucao::exercicioId, Function.identity()));

        List<UltimoExercicioDetalhe> itens = ids.stream()
                .map(id -> {
                    Exercicio exercicio = exercicios.get(id);
                    if (exercicio == null) {
                        return null;
                    }
                    UltimaExecucao ultima = ultimas.get(id);
                    return new UltimoExercicioDetalhe(id, exercicio.nomeExibicao(), exercicio.getGrupoMuscular(),
                            TreinoDetalhes.primeiraImagem(exercicio), ultima == null ? null : ultima.data(),
                            ultima == null ? List.of() : ultima.series().stream()
                                    .map(serie -> new SerieDetalhe(serie.numero(), serie.repeticoes(),
                                            serie.cargaKg()))
                                    .toList());
                })
                .filter(Objects::nonNull)
                .toList();

        return new UltimoTreinoDaFicha(ficha.getId(), itens);
    }
}
