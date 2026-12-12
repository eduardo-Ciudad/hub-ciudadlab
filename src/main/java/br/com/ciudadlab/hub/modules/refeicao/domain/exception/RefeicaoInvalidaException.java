package br.com.ciudadlab.hub.modules.refeicao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class RefeicaoInvalidaException extends DomainException {

    public RefeicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
