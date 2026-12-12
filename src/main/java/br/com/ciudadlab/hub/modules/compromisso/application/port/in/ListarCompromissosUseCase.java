package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ListarCompromissosUseCase {

    List<CompromissoDetalhe> executar(UUID usuarioId);
}
