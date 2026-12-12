package br.com.ciudadlab.hub.modules.compromisso.domain.exception;

import br.com.ciudadlab.hub.shared.domain.DomainException;

public class NotificacaoSemHorarioException extends DomainException {

    public NotificacaoSemHorarioException(String mensagem) {
        super(mensagem);
    }
}
