package br.com.ciudadlab.hub.modules.anotacao.adapter.in.web;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AnotacaoDetalhe;

import java.time.Instant;
import java.util.UUID;

public record AnotacaoResponse(UUID id, String texto, Instant lembrarEm, boolean concluida, Instant concluidaEm,
                               Instant criadoEm, Instant atualizadoEm) {

    public static AnotacaoResponse de(AnotacaoDetalhe detalhe) {
        return new AnotacaoResponse(detalhe.id(), detalhe.texto(), detalhe.lembrarEm(), detalhe.concluida(),
                detalhe.concluidaEm(), detalhe.criadoEm(), detalhe.atualizadoEm());
    }
}
