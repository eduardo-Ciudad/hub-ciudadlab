package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.time.YearMonth;
import java.util.UUID;

public interface ResumoMensalDeTreinoUseCase {

    ResumoMensalDetalhe executar(UUID usuarioId, YearMonth mes);
}
