package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.TransacaoDetalhe;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransacaoResponse(UUID id, TipoTransacao tipo, BigDecimal valor, String descricao, LocalDate data) {

    static TransacaoResponse de(TransacaoDetalhe detalhe) {
        return new TransacaoResponse(detalhe.id(), detalhe.tipo(), detalhe.valor(), detalhe.descricao(), detalhe.data());
    }
}
