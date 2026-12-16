package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ExercicioNaoEncontradoException extends DomainException {

    public ExercicioNaoEncontradoException() {
        super("Exercício não encontrado");
    }
}
