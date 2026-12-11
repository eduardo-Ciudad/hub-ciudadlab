package br.com.ciudadlab.hub.modules.auth.application.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class RefreshTokenInvalidoException extends DomainException {

    public RefreshTokenInvalidoException() {
        super("Refresh token inválido ou expirado");
    }
}
