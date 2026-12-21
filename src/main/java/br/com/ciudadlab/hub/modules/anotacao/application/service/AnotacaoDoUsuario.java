package br.com.ciudadlab.hub.modules.anotacao.application.service;

import br.com.ciudadlab.hub.modules.anotacao.application.port.out.AnotacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.anotacao.domain.model.Anotacao;

import java.util.UUID;

final class AnotacaoDoUsuario {

    private AnotacaoDoUsuario() {
    }

    static Anotacao buscar(AnotacaoRepositoryPort repository, UUID usuarioId, UUID anotacaoId) {
        return repository.buscarPorId(anotacaoId)
                .filter(anotacao -> anotacao.pertenceA(usuarioId))
                .orElseThrow(AnotacaoNaoEncontradaException::new);
    }
}
