package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RegistrarSessaoRequest(
        @NotNull(message = "O id da sessão é obrigatório") UUID id,
        UUID compromissoId,
        @NotNull(message = "Tipo é obrigatório") TipoSessao tipo,
        String titulo,
        @NotNull(message = "Início é obrigatório") Instant inicio,
        @NotNull(message = "Fim é obrigatório") Instant fim,
        Integer duracaoSegundos,
        BigDecimal distanciaKm,
        String observacao) {
}
