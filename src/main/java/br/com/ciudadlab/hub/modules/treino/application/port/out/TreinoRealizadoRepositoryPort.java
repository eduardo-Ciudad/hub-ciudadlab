package br.com.ciudadlab.hub.modules.treino.application.port.out;

import br.com.ciudadlab.hub.modules.treino.domain.model.TreinoRealizado;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.SerieDoHistorico;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface TreinoRealizadoRepositoryPort {

    TreinoRealizado salvar(TreinoRealizado treino);

    Optional<TreinoRealizado> buscarPorSessaoId(UUID sessaoId);

    List<UltimaExecucao> ultimasExecucoes(UUID usuarioId, Collection<UUID> exercicioIds);

    List<SerieDoHistorico> seriesNoPeriodo(UUID usuarioId, Instant de, Instant ate, UUID exercicioId);

    Map<UUID, BigDecimal> melhorForcaAntes(UUID usuarioId, Instant antes);
}
