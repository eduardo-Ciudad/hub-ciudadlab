package br.com.ciudadlab.hub.modules.auth.application.port.in;

public interface RenovarTokenUseCase {

    TokensEmitidos executar(String refreshToken);
}
