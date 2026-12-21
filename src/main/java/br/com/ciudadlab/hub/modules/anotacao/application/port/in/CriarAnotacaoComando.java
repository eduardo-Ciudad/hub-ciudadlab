package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import java.time.Instant;
import java.util.UUID;

public record CriarAnotacaoComando(UUID usuarioId, String texto, Instant lembrarEm) {
}
