package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;

import java.time.LocalTime;
import java.util.UUID;

public record CompromissoDoDia(UUID id, String titulo, Categoria categoria, LocalTime horario, boolean concluido) {
}
