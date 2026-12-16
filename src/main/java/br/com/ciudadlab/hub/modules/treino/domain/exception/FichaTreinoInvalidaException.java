package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class FichaTreinoInvalidaException extends DomainException {

    public FichaTreinoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
