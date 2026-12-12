package br.com.ciudadlab.hub.modules.sessao.application.port.in;

import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface ListarSessoesUseCase {

    List<SessaoDetalhe> executar(UUID usuarioId, YearMonth mes, Modulo modulo);
}
