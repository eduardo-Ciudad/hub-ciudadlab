package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public record CompromissoRequest(
        @NotBlank(message = "Título é obrigatório") String titulo,
        @NotNull(message = "Categoria é obrigatória") Categoria categoria,
        @NotEmpty(message = "Escolha pelo menos um dia da semana") Set<DayOfWeek> dias,
        LocalTime horario,
        Boolean notificar) {

    public boolean deveNotificar() {
        return Boolean.TRUE.equals(notificar);
    }
}
