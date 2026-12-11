package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class SenhaFracaException extends DomainException {

    public SenhaFracaException(int tamanhoMinimo) {
        super("A senha deve ter pelo menos " + tamanhoMinimo + " caracteres");
    }
}
