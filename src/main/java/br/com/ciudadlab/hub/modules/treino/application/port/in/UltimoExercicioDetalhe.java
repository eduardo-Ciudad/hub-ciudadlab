package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UltimoExercicioDetalhe(UUID exercicioId, String nome, GrupoMuscular grupoMuscular, String imagem,
                                     Instant ultimaVez, List<SerieDetalhe> series) {
}
