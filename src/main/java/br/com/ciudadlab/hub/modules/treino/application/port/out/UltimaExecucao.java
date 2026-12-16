package br.com.ciudadlab.hub.modules.treino.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UltimaExecucao(UUID exercicioId, Instant data, List<SerieAnterior> series) {

    public UltimaExecucao {
        series = List.copyOf(series);
    }
}
