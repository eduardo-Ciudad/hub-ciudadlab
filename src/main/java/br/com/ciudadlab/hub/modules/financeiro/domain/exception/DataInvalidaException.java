package br.com.ciudadlab.hub.modules.financeiro.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class DataInvalidaException extends DomainException {

    public DataInvalidaException(String mensagem) {
        super(mensagem);
    }
}
