package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.UUID;

public interface ExcluirExercicioUseCase {

    void executar(UUID usuarioId, UUID exercicioId);
}
