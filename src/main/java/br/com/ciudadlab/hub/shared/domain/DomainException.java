package br.com.ciudadlab.hub.shared.domain;

public abstract class DomainException extends RuntimeException {

    protected DomainException(String mensagem) {
        super(mensagem);
    }
}
