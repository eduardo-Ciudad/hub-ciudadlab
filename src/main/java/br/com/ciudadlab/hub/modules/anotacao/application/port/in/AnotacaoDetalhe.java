package br.com.ciudadlab.hub.modules.anotacao.application.port.in;

import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;

import java.time.Instant;
import java.util.UUID;

public record AnotacaoDetalhe(UUID id, String texto, Instant lembrarEm, boolean concluida, Instant concluidaEm,
                              Instant criadoEm, Instant atualizadoEm) {

    public static AnotacaoDetalhe de(Anotacao anotacao) {
        return new AnotacaoDetalhe(anotacao.getId(), anotacao.getTexto(), anotacao.getLembrarEm(),
                anotacao.estaConcluida(), anotacao.getConcluidaEm(), anotacao.getCriadoEm(), anotacao.getAtualizadoEm());
    }
}
