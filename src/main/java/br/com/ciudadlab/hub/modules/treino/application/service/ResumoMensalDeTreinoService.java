package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDeTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.application.port.out.TreinoRealizadoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensalDeTreino;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Transactional(readOnly = true)
public class ResumoMensalDeTreinoService implements ResumoMensalDeTreinoUseCase {

    private final TreinoRealizadoRepositoryPort treinoRepository;
    private final ExercicioRepositoryPort exercicioRepository;
    private final Clock clock;

    public ResumoMensalDeTreinoService(TreinoRealizadoRepositoryPort treinoRepository,
                                       ExercicioRepositoryPort exercicioRepository, Clock clock) {
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
        this.clock = clock;
    }

    @Override
    public ResumoMensalDetalhe executar(UUID usuarioId, YearMonth mes) {
        MesDeReferencia atual = MesDeReferencia.de(mes, clock);
        MesDeReferencia anterior = atual.anterior();

        List<SerieDoHistorico> doMes = treinoRepository.seriesNoPeriodo(usuarioId, atual.de(), atual.ate(), null);
        List<SerieDoHistorico> doMesAnterior = treinoRepository.seriesNoPeriodo(usuarioId, anterior.de(),
                anterior.ate(), null);
        Map<UUID, BigDecimal> melhorAntes = treinoRepository.melhorForcaAntes(usuarioId, atual.de());

        Set<UUID> ids = Stream.concat(doMes.stream(), doMesAnterior.stream())
                .map(SerieDoHistorico::exercicioId)
                .collect(Collectors.toSet());
        Map<UUID, Exercicio> exercicios = ExerciciosDaFicha.carregar(exercicioRepository, ids);
        Map<UUID, GrupoMuscular> grupos = exercicios.values().stream()
                .collect(Collectors.toMap(Exercicio::getId, Exercicio::getGrupoMuscular));

        ResumoMensal resumo = ResumoMensalDeTreino.calcular(atual.mes(), doMes, doMesAnterior, melhorAntes, grupos);

        List<ResumoMensalDetalhe.Exercicio> itens = resumo.exercicios().stream()
                .map(item -> {
                    Exercicio exercicio = exercicios.get(item.exercicioId());
                    return exercicio == null ? null : new ResumoMensalDetalhe.Exercicio(item.exercicioId(),
                            exercicio.nomeExibicao(), exercicio.getGrupoMuscular(),
                            TreinoDetalhes.primeiraImagem(exercicio), item.vezes(), item.cargaMaximaKg(),
                            item.forcaEstimadaKg(), item.variacaoForcaKg(), item.recorde());
                })
                .filter(Objects::nonNull)
                .toList();
        List<ResumoMensalDetalhe.Recorde> recordes = resumo.recordes().stream()
                .filter(recorde -> exercicios.containsKey(recorde.exercicioId()))
                .map(recorde -> new ResumoMensalDetalhe.Recorde(recorde.exercicioId(),
                        exercicios.get(recorde.exercicioId()).nomeExibicao(), recorde.forcaEstimadaKg(),
                        recorde.anteriorKg()))
                .toList();

        return new ResumoMensalDetalhe(resumo.mes(), resumo.treinos(), resumo.duracaoTotalSegundos(),
                resumo.series(), resumo.volumeKg(), resumo.comparacao(), resumo.diasComTreino(), resumo.porGrupo(),
                itens, recordes);
    }
}
