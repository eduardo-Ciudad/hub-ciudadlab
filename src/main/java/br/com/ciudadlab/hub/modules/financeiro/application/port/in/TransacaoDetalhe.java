package br.com.ciudadlab.hub.modules.financeiro.application.port.in;

import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransacaoDetalhe(UUID id, TipoTransacao tipo, BigDecimal valor, String descricao, LocalDate data) {

    public static TransacaoDetalhe de(Transacao transacao) {
        return new TransacaoDetalhe(transacao.getId(), transacao.getTipo(), transacao.getValor(),
                transacao.getDescricao(), transacao.getData());
    }
}
