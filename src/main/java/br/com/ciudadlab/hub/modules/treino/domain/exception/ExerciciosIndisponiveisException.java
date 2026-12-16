package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ExerciciosIndisponiveisException extends DomainException {

    private final List<UUID> exercicioIds;

    public ExerciciosIndisponiveisException(Collection<UUID> exercicioIds) {
        super("Exercícios indisponíveis: " + exercicioIds.stream().map(UUID::toString)
                .collect(Collectors.joining(", ")));
        this.exercicioIds = List.copyOf(exercicioIds);
    }

    public List<UUID> getExercicioIds() {
        return exercicioIds;
    }
}
