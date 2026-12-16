package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ExercicioDuplicadoException extends DomainException {

    public ExercicioDuplicadoException() {
        super("Já existe um exercício seu com esse nome");
    }
}
