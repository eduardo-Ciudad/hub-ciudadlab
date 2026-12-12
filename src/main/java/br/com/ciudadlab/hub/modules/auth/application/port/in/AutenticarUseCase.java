package br.com.ciudadlab.hub.modules.auth.application.port.in;

public interface AutenticarUseCase {

    TokensEmitidos executar(AutenticarComando comando);
}
