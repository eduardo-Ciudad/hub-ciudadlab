package br.com.ciudadlab.hub.modules.treino.domain.model;

import java.util.List;
import java.util.UUID;

public record ExercicioExecutado(UUID exercicioId, List<SerieExecutada> series) {
}
