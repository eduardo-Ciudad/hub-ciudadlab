package br.com.ciudadlab.hub.modules.sessao.application.port.out;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface CompromissoVinculoPort {

    Optional<CompromissoVinculado> buscarDoUsuario(UUID usuarioId, UUID compromissoId);

    void concluir(UUID usuarioId, UUID compromissoId, LocalDate data);
}
