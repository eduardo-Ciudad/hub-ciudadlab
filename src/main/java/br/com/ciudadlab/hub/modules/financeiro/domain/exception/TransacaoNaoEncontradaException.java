package br.com.ciudadlab.hub.modules.financeiro.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class TransacaoNaoEncontradaException extends DomainException {

    public TransacaoNaoEncontradaException() {
        super("Transação não encontrada");
    }
}
