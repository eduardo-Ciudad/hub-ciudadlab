package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ExercicioNaoEditavelException extends DomainException {

    public ExercicioNaoEditavelException() {
        super("Exercícios do catálogo não podem ser alterados");
    }
}
