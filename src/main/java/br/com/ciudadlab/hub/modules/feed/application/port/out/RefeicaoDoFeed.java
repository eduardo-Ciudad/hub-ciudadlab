package br.com.ciudadlab.hub.modules.feed.application.port.out;

import java.time.LocalTime;
import java.util.UUID;

public record RefeicaoDoFeed(UUID id, String nome, LocalTime horario, boolean comeu) {
}
