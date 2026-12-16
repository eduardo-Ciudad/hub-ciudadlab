package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.out.FichaTreinoRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.model.FichaTreino;

import java.util.UUID;

final class FichaDoUsuario {

    private FichaDoUsuario() {
    }

    static FichaTreino buscar(FichaTreinoRepositoryPort repository, UUID usuarioId, UUID fichaId) {
        return repository.buscarPorId(fichaId)
                .filter(FichaTreino::isAtiva)
                .filter(ficha -> ficha.pertenceA(usuarioId))
                .orElseThrow(FichaTreinoNaoEncontradaException::new);
    }
}
