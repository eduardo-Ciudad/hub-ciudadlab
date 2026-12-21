package br.com.ciudadlab.hub.modules.anotacao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class AnotacaoNaoEncontradaException extends DomainException {

    public AnotacaoNaoEncontradaException() {
        super("Anotação não encontrada");
    }
}
