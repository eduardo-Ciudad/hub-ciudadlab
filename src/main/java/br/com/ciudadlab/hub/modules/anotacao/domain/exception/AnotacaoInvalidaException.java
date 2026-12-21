package br.com.ciudadlab.hub.modules.anotacao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class AnotacaoInvalidaException extends DomainException {

    public AnotacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
