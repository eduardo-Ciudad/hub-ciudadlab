package br.com.ciudadlab.hub.modules.auth.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class EmailInvalidoException extends DomainException {

    public EmailInvalidoException() {
        super("E-mail inválido");
    }
}
