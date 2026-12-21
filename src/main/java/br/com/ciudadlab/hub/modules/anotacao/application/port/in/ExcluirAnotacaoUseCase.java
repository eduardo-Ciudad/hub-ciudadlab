package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import java.util.UUID;

public interface ExcluirAnotacaoUseCase {

    void executar(UUID usuarioId, UUID anotacaoId);
}
