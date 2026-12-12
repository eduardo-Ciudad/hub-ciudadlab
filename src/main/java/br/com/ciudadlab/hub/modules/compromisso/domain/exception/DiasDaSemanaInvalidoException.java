package br.com.ciudadlab.hub.modules.compromisso.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class DiasDaSemanaInvalidoException extends DomainException {

    public DiasDaSemanaInvalidoException(String mensagem) {
        super(mensagem);
    }
}
