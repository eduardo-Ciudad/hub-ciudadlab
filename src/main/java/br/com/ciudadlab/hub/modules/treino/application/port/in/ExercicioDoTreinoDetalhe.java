package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ExercicioDoTreinoDetalhe(UUID exercicioId, String nome, GrupoMuscular grupoMuscular, String imagem,
                                       BigDecimal volumeKg, List<SerieDetalhe> series) {
}
