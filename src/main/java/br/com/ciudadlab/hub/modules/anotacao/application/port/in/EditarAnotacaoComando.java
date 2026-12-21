package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import java.time.Instant;
import java.util.UUID;

public record EditarAnotacaoComando(UUID usuarioId, UUID anotacaoId, String texto, Instant lembrarEm) {
}
