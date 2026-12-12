package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

import java.time.LocalTime;
import java.util.UUID;

public record CriarRefeicaoComando(UUID usuarioId, String nome, LocalTime horario) {
}
