package br.com.ciudadlab.hub.modules.feed.application.port.out;

import java.time.LocalTime;
import java.util.UUID;

public record CompromissoDoFeed(UUID id, String titulo, String categoria, LocalTime horario, boolean concluido) {
}
