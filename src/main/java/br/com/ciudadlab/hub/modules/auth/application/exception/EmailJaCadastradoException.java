package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class EmailJaCadastradoException extends DomainException {

    public EmailJaCadastradoException() {
        super("Já existe um usuário com este e-mail");
    }
}
