package br.com.ciudadlab.hub.modules.sessao.application.service;

import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.exception.SessaoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;

import java.util.UUID;

final class SessaoDoUsuario {

    private SessaoDoUsuario() {
    }

    static Sessao buscar(SessaoRepositoryPort repository, UUID usuarioId, UUID sessaoId) {
        return repository.buscarPorId(sessaoId)
                .filter(sessao -> sessao.pertenceA(usuarioId))
                .orElseThrow(SessaoNaoEncontradaException::new);
    }
}
