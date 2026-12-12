package br.com.ciudadlab.hub.modules.feed.application.port.out;

import java.time.YearMonth;
import java.util.UUID;

public interface FinanceiroFonte {

    FinanceiroDoFeed resumo(UUID usuarioId, YearMonth mes);
}
