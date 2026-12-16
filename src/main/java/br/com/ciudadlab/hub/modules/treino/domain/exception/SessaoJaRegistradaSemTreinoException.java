package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class SessaoJaRegistradaSemTreinoException extends DomainException {

    public SessaoJaRegistradaSemTreinoException() {
        super("Esta sessão já foi registrada sem treino");
    }
}
