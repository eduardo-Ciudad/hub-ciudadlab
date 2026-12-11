package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface ListarTransacoesUseCase {

    List<TransacaoDetalhe> executar(UUID usuarioId, YearMonth mes);
}
