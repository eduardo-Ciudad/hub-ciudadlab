package br.com.ciudadlab.hub.modules.feed.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SessoesFonte {

    List<SessaoDoFeed> doDia(UUID usuarioId, LocalDate data);
}
