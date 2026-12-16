package br.com.ciudadlab.hub.modules.treino.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class LetraDeFichaEmUsoException extends DomainException {

    public LetraDeFichaEmUsoException(String letra) {
        super("Você já tem uma ficha com a letra " + letra);
    }
}
