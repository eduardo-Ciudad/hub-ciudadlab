package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import java.util.UUID;

public interface AlterarConclusaoAnotacaoUseCase {

    AnotacaoDetalhe executar(UUID usuarioId, UUID anotacaoId, boolean concluida);
}
