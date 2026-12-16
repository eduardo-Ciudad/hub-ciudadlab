package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class FichaTreinoNaoEncontradaException extends DomainException {

    public FichaTreinoNaoEncontradaException() {
        super("Ficha de treino não encontrada");
    }
}
