package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class TreinoInvalidoException extends DomainException {

    public TreinoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
