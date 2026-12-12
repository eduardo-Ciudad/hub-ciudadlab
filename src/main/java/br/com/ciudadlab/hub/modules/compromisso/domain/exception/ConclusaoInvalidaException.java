package br.com.ciudadlab.hub.modules.compromisso.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ConclusaoInvalidaException extends DomainException {

    public ConclusaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
