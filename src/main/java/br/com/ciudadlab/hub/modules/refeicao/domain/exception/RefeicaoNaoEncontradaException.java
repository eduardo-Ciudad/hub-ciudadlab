package br.com.ciudadlab.hub.modules.refeicao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class RefeicaoNaoEncontradaException extends DomainException {

    public RefeicaoNaoEncontradaException() {
        super("Refeição não encontrada");
    }
}
