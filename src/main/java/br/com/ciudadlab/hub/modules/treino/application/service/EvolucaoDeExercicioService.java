package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDeExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensalDeTreino;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class EvolucaoDeExercicioService implements EvolucaoDeExercicioUseCase {

    static final int MESES_MAXIMOS = 24;

    private final TreinoRealizadoRepositoryPort treinoRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final Clock clock;

    public EvolucaoDeExercicioService(TreinoRealizadoRepositoryPort treinoRepository,
                                      ExercicioRepositoryPort exercicioRepository, Clock clock) {
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
        this.clock = clock;
    }

    @Override
    public EvolucaoDetalhe executar(UUID usuarioId, UUID exercicioId, int meses) {
        if (meses < 1 || meses > MESES_MAXIMOS) {
            throw new TreinoInvalidoException("Meses deve ser entre 1 e " + MESES_MAXIMOS);
        }
        Exercicio exercicio = ExercicioDoUsuario.visivel(exercicioRepository, usuarioId, exercicioId);

        YearMonth ultimo = MesDeReferencia.atual(clock);
        YearMonth primeiro = ultimo.minusMonths(meses - 1L);
        List<SerieDoHistorico> series = treinoRepository.seriesNoPeriodo(usuarioId, MesDeReferencia.inicio(primeiro),
                MesDeReferencia.inicio(ultimo.plusMonths(1)), exercicioId);

        return new EvolucaoDetalhe(exercicio.getId(), exercicio.nomeExibicao(), exercicio.getGrupoMuscular(),
                ResumoMensalDeTreino.evolucao(ultimo, meses, series));
    }
}
