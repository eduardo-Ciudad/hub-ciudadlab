package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.time.LocalTime;
import java.util.UUID;

public record RefeicaoDoDia(UUID id, String nome, LocalTime horario, boolean comeu) {
}
