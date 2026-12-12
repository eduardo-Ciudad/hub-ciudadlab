package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SessaoResponse(UUID id, UUID compromissoId, TipoSessao tipo, Modulo modulo, String titulo, Instant inicio,
                             Instant fim, int duracaoSegundos, BigDecimal distanciaKm, String observacao) {

    static SessaoResponse de(SessaoDetalhe detalhe) {
        return new SessaoResponse(detalhe.id(), detalhe.compromissoId(), detalhe.tipo(), detalhe.modulo(),
                detalhe.titulo(), detalhe.inicio(), detalhe.fim(), detalhe.duracaoSegundos(), detalhe.distanciaKm(),
                detalhe.observacao());
    }
}
