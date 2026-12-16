package br.com.ciudadlab.hub.modules.treino.application.port.out;

import java.time.Instant;
import java.util.UUID;

public record SessaoDoTreino(UUID id, String titulo, Instant inicio, Instant fim, int duracaoSegundos,
                             String observacao, boolean criada) {
}
