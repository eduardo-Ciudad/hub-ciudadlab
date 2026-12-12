package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class CredenciaisInvalidasException extends DomainException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos");
    }
}
