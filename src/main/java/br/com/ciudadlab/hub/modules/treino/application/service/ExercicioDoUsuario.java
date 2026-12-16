package br.com.ciudadlab.hub.modules.treino.application.service;

import br.com.ciudadlab.hub.modules.treino.application.port.out.ExercicioRepositoryPort;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Exercicio;

import java.util.UUID;

final class ExercicioDoUsuario {

    private ExercicioDoUsuario() {
    }

    static Exercicio visivel(ExercicioRepositoryPort repository, UUID usuarioId, UUID exercicioId) {
        return repository.buscarPorId(exercicioId)
                .filter(exercicio -> exercicio.visivelPara(usuarioId))
                .orElseThrow(ExercicioNaoEncontradoException::new);
    }

    static Exercicio proprio(ExercicioRepositoryPort repository, UUID usuarioId, UUID exercicioId) {
        Exercicio exercicio = visivel(repository, usuarioId, exercicioId);
        if (exercicio.isCatalogo()) {
            throw new ExercicioNaoEditavelException();
        }
        return exercicio;
    }
}
