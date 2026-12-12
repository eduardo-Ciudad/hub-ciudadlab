package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.util.UUID;

public interface AlterarStatusRefeicaoUseCase {

    RefeicaoDetalhe executar(UUID usuarioId, UUID refeicaoId, boolean ativa);
}
