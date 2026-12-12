package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
        @NotNull(message = "Tipo é obrigatório") TipoTransacao tipo,
        @NotNull(message = "Valor é obrigatório") BigDecimal valor,
        @NotBlank(message = "Descrição é obrigatória") String descricao,
        @NotNull(message = "Data é obrigatória") LocalDate data) {
}
