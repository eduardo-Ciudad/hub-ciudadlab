package br.com.ciudadlab.hub.modules.refeicao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class RefeicaoDuplicadaException extends DomainException {

    public RefeicaoDuplicadaException() {
        super("Já existe uma refeição com este nome");
    }
}
