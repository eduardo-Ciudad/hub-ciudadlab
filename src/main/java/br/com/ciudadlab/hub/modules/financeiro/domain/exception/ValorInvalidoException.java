package br.com.ciudadlab.hub.modules.financeiro.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class ValorInvalidoException extends DomainException {

    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}
