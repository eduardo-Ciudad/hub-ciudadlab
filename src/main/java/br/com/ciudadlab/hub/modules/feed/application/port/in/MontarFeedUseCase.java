package br.com.ciudadlab.hub.modules.feed.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface MontarFeedUseCase {

    Feed executar(UUID usuarioId, LocalDate data);
}
