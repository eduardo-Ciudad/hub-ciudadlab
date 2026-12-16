package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.UUID;

public interface BuscarTreinoRealizadoUseCase {

    TreinoRealizadoDetalhe executar(UUID usuarioId, UUID sessaoId);
}
