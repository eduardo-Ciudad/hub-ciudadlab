package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ExercicioInvalidoException extends DomainException {

    public ExercicioInvalidoException(String mensagem) {
        super(mensagem);
    }
}
