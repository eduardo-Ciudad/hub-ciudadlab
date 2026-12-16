package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.domain.model.ExercicioExecutado;
import br.com.ciudadlab.hub.modules.treino.domain.model.SerieExecutada;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RegistrarTreinoRequest(
        @NotNull(message = "O id da sessão é obrigatório") UUID id,
        UUID fichaId,
        UUID compromissoId,
        @NotNull(message = "Início é obrigatório") Instant inicio,
        @NotNull(message = "Fim é obrigatório") Instant fim,
        Integer duracaoSegundos,
        String observacao,
        @NotEmpty(message = "Registre ao menos um exercício") List<@NotNull @Valid Exercicio> exercicios) {

    public record Exercicio(@NotNull(message = "Exercício é obrigatório") UUID exercicioId,
                            @NotEmpty(message = "Registre ao menos uma série") List<@NotNull @Valid Serie> series) {
    }

    public record Serie(@NotNull(message = "Repetições são obrigatórias") Integer repeticoes, BigDecimal cargaKg) {
    }

    List<ExercicioExecutado> exerciciosExecutados() {
        return exercicios.stream()
                .map(exercicio -> new ExercicioExecutado(exercicio.exercicioId(), exercicio.series().stream()
                        .map(serie -> new SerieExecutada(serie.repeticoes(), serie.cargaKg()))
                        .toList()))
                .toList();
    }
}
