package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.time.LocalTime;
import java.util.UUID;

public record EditarRefeicaoComando(UUID usuarioId, UUID refeicaoId, String nome, LocalTime horario) {
}
