package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.UUID;

public interface EvolucaoDeExercicioUseCase {

    EvolucaoDetalhe executar(UUID usuarioId, UUID exercicioId, int meses);
}
