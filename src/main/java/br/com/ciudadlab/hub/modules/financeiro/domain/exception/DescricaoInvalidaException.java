package br.com.ciudadlab.hub.modules.financeiro.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class DescricaoInvalidaException extends DomainException {

    public DescricaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
