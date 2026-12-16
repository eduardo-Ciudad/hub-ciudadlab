package br.com.ciudadlab.hub.modules.treino.application.port.out;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RegistroDeSessaoPort {

    SessaoDoTreino registrarAcademia(UUID sessaoId, UUID usuarioId, UUID compromissoId, String titulo,
                                     Instant inicio, Instant fim, Integer duracaoSegundos, String observacao);

    Optional<SessaoDoTreino> buscar(UUID usuarioId, UUID sessaoId);
}
