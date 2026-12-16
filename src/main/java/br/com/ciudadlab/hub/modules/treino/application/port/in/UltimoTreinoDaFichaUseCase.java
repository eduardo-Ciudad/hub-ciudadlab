package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.UUID;

public interface UltimoTreinoDaFichaUseCase {

    UltimoTreinoDaFicha executar(UUID usuarioId, UUID fichaId);
}
