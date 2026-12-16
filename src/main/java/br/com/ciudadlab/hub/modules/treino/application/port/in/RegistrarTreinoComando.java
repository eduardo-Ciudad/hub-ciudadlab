package br.com.ciudadlab.hub.modules.treino.application.port.in;

import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RegistrarTreinoComando(UUID sessaoId, UUID usuarioId, UUID fichaId, UUID compromissoId,
                                     Instant inicio, Instant fim, Integer duracaoSegundos, String observacao,
                                     List<ExercicioExecutado> exercicios) {
}
