package br.com.ciudadlab.hub.modules.sessao.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class SessaoIdEmUsoException extends DomainException {

    public SessaoIdEmUsoException() {
        super("Este id de sessão já está em uso");
    }
}
