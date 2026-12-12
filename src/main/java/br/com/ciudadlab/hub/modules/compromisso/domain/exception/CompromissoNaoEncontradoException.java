package br.com.ciudadlab.hub.modules.compromisso.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class CompromissoNaoEncontradoException extends DomainException {

    public CompromissoNaoEncontradoException() {
        super("Compromisso não encontrado");
    }
}
