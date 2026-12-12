package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import java.util.UUID;

public interface ExcluirSessaoUseCase {

    void executar(UUID usuarioId, UUID sessaoId);
}
