package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ListarAnotacoesUseCase {

    List<AnotacaoDetalhe> executar(UUID usuarioId, StatusAnotacao status);
}
