package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ListarRefeicoesUseCase {

    List<RefeicaoDetalhe> executar(UUID usuarioId);
}
