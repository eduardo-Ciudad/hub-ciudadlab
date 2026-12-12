package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import java.util.UUID;

public interface AlterarStatusCompromissoUseCase {

    CompromissoDetalhe executar(UUID usuarioId, UUID compromissoId, boolean ativo);
}
