package br.com.ciudadlab.hub.modules.auth.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class NomeInvalidoException extends DomainException {

    public NomeInvalidoException(String mensagem) {
        super(mensagem);
    }
}
