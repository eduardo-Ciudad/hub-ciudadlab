package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.UUID;

public interface BuscarExercicioUseCase {

    ExercicioDetalhe executar(UUID usuarioId, UUID exercicioId);
}
