package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import java.util.UUID;

public interface ExcluirTransacaoUseCase {

    void executar(UUID usuarioId, UUID transacaoId);
}
