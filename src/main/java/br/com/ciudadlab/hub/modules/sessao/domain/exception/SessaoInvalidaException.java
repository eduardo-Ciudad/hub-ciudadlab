package br.com.ciudadlab.hub.modules.sessao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class SessaoInvalidaException extends DomainException {

    public SessaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
