package br.com.ciudadlab.hub.modules.compromisso.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class TituloInvalidoException extends DomainException {

    public TituloInvalidoException(String mensagem) {
        super(mensagem);
    }
}
