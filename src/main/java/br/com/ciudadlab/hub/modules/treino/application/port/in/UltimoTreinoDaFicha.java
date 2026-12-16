package br.com.ciudadlab.hub.modules.treino.application.port.in;

import java.util.List;
import java.util.UUID;

public record UltimoTreinoDaFicha(UUID fichaId, List<UltimoExercicioDetalhe> exercicios) {
}
