package br.com.ciudadlab.hub.modules.sessao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class SessaoNaoEncontradaException extends DomainException {

    public SessaoNaoEncontradaException() {
        super("Sessão não encontrada");
    }
}
