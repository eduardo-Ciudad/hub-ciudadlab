package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.List;
import java.util.UUID;

public record EditarFichaComando(UUID usuarioId, UUID fichaId, String letra, String titulo, String descricao,
                                 List<UUID> exercicioIds) {
}
