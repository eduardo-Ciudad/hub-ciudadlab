package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class RegistroDesabilitadoException extends DomainException {

    public RegistroDesabilitadoException() {
        super("O cadastro de novos usuários está desabilitado");
    }
}
