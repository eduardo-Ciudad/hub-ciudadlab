package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class UsuarioNaoEncontradoException extends DomainException {

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado");
    }
}
