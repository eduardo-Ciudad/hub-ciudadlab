package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class TreinoNaoEncontradoException extends DomainException {

    public TreinoNaoEncontradoException() {
        super("Treino não encontrado");
    }
}
