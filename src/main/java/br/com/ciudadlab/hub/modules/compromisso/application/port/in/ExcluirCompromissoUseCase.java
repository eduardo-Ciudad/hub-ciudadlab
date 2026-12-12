package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import java.util.UUID;

public interface ExcluirCompromissoUseCase {

    void executar(UUID usuarioId, UUID compromissoId);
}
