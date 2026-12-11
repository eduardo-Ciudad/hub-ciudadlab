package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import java.time.YearMonth;
import java.util.UUID;

public interface ResumoMensalUseCase {

    ResumoMensal executar(UUID usuarioId, YearMonth mes);
}
