package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TreinoRealizadoDetalhe(UUID sessaoId, UUID fichaId, String fichaLetra, String fichaTitulo,
                                     String titulo, Instant inicio, Instant fim, int duracaoSegundos,
                                     String observacao, BigDecimal volumeKg,
                                     List<ExercicioDoTreinoDetalhe> exercicios) {
}
