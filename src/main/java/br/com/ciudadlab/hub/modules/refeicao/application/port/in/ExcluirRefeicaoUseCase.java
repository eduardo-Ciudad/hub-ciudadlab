package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.util.UUID;

public interface ExcluirRefeicaoUseCase {

    void executar(UUID usuarioId, UUID refeicaoId);
}
