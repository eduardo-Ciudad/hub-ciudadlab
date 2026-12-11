package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RegistrarTransacaoComando(UUID usuarioId, TipoTransacao tipo, BigDecimal valor, String descricao,
                                        LocalDate data) {
}
